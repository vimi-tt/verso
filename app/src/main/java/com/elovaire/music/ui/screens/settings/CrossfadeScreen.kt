package elovaire.music.droidbeauty.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import elovaire.music.droidbeauty.app.domain.model.AppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.LocalAppLanguage
import elovaire.music.droidbeauty.app.ui.i18n.settingsCopy
import elovaire.music.droidbeauty.app.ui.screens.common.ModuleCard
import elovaire.music.droidbeauty.app.ui.theme.ElovaireSpacing

@Composable
internal fun CrossfadeScreen(
    enabled: Boolean,
    bottomPadding: Dp,
    onBack: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
) {
    val listState = remember { androidx.compose.foundation.lazy.LazyListState() }
    val language = LocalAppLanguage.current
    val copy = settingsCopy(language)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .ensureSingleItemRubberBand(listState),
            contentPadding = PaddingValues(
                start = ElovaireSpacing.screenHorizontalPadding,
                top = topBarOccupiedHeight() + 20.dp,
                end = ElovaireSpacing.screenHorizontalPadding,
                bottom = bottomPadding + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(ElovaireSpacing.sectionVerticalGap),
        ) {
            item {
                ModuleCard {
                    SettingToggleRow(
                        title = copy.crossfadeTitle,
                        subtitle = when (language) {
                            AppLanguage.Portuguese -> "Diminui o som da música atual enquanto a próxima começa"
                            AppLanguage.Spanish -> "Baja el volumen de la canción actual mientras empieza la siguiente"
                            AppLanguage.French -> "Baisse le volume du titre en cours pendant que le suivant démarre"
                            else -> "Fades out the current track as the next one fades in"
                        },
                        enabled = enabled,
                        onEnabledChanged = onEnabledChanged,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        PinnedBackTopBar(
            title = copy.crossfadeTitle,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}
