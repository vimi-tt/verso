package elovaire.music.droidbeauty.app.ui.screens.library.recap

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import elovaire.music.droidbeauty.app.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory cache of rendered 1080x1920 Recap slide bitmaps for instant sharing/saving.
 */
internal object RecapExportCache {
    private val renderedByKey = ConcurrentHashMap<String, Bitmap>()

    fun get(key: String): Bitmap? = renderedByKey[key]?.takeIf { !it.isRecycled }

    fun put(key: String, bitmap: Bitmap) {
        if (renderedByKey.size > 16) {
            renderedByKey.clear()
        }
        renderedByKey[key] = bitmap
    }

    fun clear() {
        renderedByKey.clear()
    }
}

/**
 * Renders a captured slide bitmap onto a crisp 1080x1920 vertical canvas with the slide's
 * exact background gradient and discrete "Verso Recap [year]" brand watermark at the base.
 */
internal fun renderRecapSlideTo1080x1920(
    source: Bitmap,
    bgTopArgb: Int,
    bgBottomArgb: Int,
    onColorArgb: Int,
    watermarkText: String,
): Bitmap {
    val width = 1080
    val height = 1920
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(out)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            bgTopArgb,
            bgBottomArgb,
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val softwareSource = if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        source.config == Bitmap.Config.HARDWARE
    ) {
        source.copy(Bitmap.Config.ARGB_8888, false)
    } else {
        source
    }
    try {
        val topPad = 88f
        val bottomPad = 148f
        val sidePad = 48f
        val maxW = width - sidePad * 2f
        val maxH = height - topPad - bottomPad
        val scale = minOf(
            maxW / softwareSource.width.coerceAtLeast(1),
            maxH / softwareSource.height.coerceAtLeast(1),
        )
        val drawW = softwareSource.width * scale
        val drawH = softwareSource.height * scale
        val left = (width - drawW) / 2f
        val top = topPad + (maxH - drawH) / 2f
        val dst = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(
            softwareSource,
            null,
            dst,
            Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG),
        )
    } finally {
        if (softwareSource !== source && !softwareSource.isRecycled) {
            softwareSource.recycle()
        }
    }

    // Discrete "Verso Recap [year]" watermark at base (no third-party logos)
    val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = onColorArgb
        alpha = 165
        textSize = 30f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        letterSpacing = 0.08f
    }
    canvas.drawText(watermarkText, width / 2f, height - 64f, watermarkPaint)

    return out
}

internal suspend fun saveRecapBitmapToGallery(
    context: Context,
    bitmap: Bitmap,
    filename: String,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Verso")
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values,
            ) ?: return@runCatching false
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            } ?: return@runCatching false
            true
        } else {
            val dir = File(context.cacheDir, "recap").apply { mkdirs() }
            val file = File(dir, filename)
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            true
        }
    }.getOrDefault(false)
}

internal suspend fun shareRecapBitmap(
    context: Context,
    bitmap: Bitmap,
    title: String,
): Boolean {
    val uri = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "encore").apply { mkdirs() }
            val file = File(dir, "verso-encore-1080x1920.png")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.update.fileprovider",
                file,
            )
        }.getOrNull()
    } ?: return false

    return runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)
}
