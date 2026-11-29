package elovaire.music.droidbeauty.app.data.update

internal object AppVersionPolicy {
    fun normalize(raw: String): String {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V").trim()
        val codenameMatch = CODENAME_REGEX.matchEntire(trimmed)
        if (codenameMatch != null) {
            val instrument = codenameMatch.groupValues[1].lowercase().replaceFirstChar { it.titlecase() }
            val number = codenameMatch.groupValues[2]
                .split(".")
                .joinToString(".") { it.trimLeadingZeros() }
            return "$instrument $number"
        }
        return trimmed
    }

    fun resolve(tagName: String, releaseName: String, assetFileName: String): String {
        // Prefer explicit numeric version tags first (e.g. v2.0, 2.0.1, release-2.4.1)
        VERSION_CANDIDATE_REGEX.find(tagName.trim())?.groups?.get(1)?.value
            ?.let(::normalize)
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        sequenceOf(releaseName, tagName, assetFileName)
            .mapNotNull { candidate ->
                CODENAME_CANDIDATE_REGEX.find(candidate.trim())?.let { match ->
                    val name = match.groupValues[1]
                    if (name.equals("verso", ignoreCase = true) || name.equals("release", ignoreCase = true)) {
                        null
                    } else {
                        "$name ${match.groupValues[2]}"
                    }
                }
            }
            .firstOrNull()
            ?.let(::normalize)
            ?.let { return it }

        sequenceOf(tagName, releaseName, assetFileName)
            .map { VERSION_CANDIDATE_REGEX.find(it.trim())?.groups?.get(1)?.value }
            .firstOrNull { !it.isNullOrBlank() }
            ?.let(::normalize)
            ?.let { return it }
        return ""
    }

    fun isNewer(candidate: String, installed: String): Boolean {
        return compare(candidate, installed) > 0
    }

    fun isSame(left: String, right: String): Boolean {
        val leftCodename = parseCodename(left)
        val rightCodename = parseCodename(right)
        if (leftCodename != null && rightCodename != null) {
            return leftCodename.instrument.equals(rightCodename.instrument, ignoreCase = true) &&
                compareNumeric(leftCodename.number, rightCodename.number) == 0
        }
        val leftVersion = parse(left) ?: return false
        val rightVersion = parse(right) ?: return false
        return leftVersion.compareTo(rightVersion) == 0
    }

    fun installerHandoffCompleted(
        installedVersion: String,
        expectedVersion: String,
        versionBeforeHandoff: String,
    ): Boolean {
        return isSame(installedVersion, expectedVersion) ||
            isNewer(installedVersion, versionBeforeHandoff)
    }

    fun compare(left: String, right: String): Int {
        val leftCodename = parseCodename(left)
        val rightCodename = parseCodename(right)
        if (leftCodename != null && rightCodename != null) {
            if (leftCodename.instrument.equals(rightCodename.instrument, ignoreCase = true)) {
                return compareNumeric(leftCodename.number, rightCodename.number)
            }
            return leftCodename.instrument.compareTo(rightCodename.instrument, ignoreCase = true)
        }
        // Numeric releases >= 2.0 supersede legacy instrument codenames (Arcodeon..Djembe);
        // codenames remain newer than legacy 1.x betas.
        if (leftCodename != null) {
            val rightVersion = parse(right) ?: return 0
            return if (compareNumeric(rightVersion.major, "2") >= 0) -1 else 1
        }
        if (rightCodename != null) {
            val leftVersion = parse(left) ?: return 0
            return if (compareNumeric(leftVersion.major, "2") >= 0) 1 else -1
        }
        val leftVersion = parse(left) ?: return 0
        val rightVersion = parse(right) ?: return 0
        return leftVersion.compareTo(rightVersion)
    }

    private data class CodenameVersion(
        val instrument: String,
        val number: String,
    )

    private fun parseCodename(raw: String): CodenameVersion? {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V").trim()
        val match = CODENAME_REGEX.matchEntire(trimmed) ?: return null
        return CodenameVersion(
            instrument = match.groupValues[1],
            number = match.groupValues[2].trimLeadingZeros(),
        )
    }

    private fun parse(raw: String): ComparableVersion? {
        val match = VERSION_REGEX.matchEntire(raw.trim()) ?: return null
        val numbers = match.groupValues[1].split('.')
        val major = numbers[0].trimLeadingZeros()
        val minor = numbers.getOrElse(1) { "0" }.trimLeadingZeros()
        val patch = numbers.getOrElse(2) { "0" }.trimLeadingZeros()
        val preRelease = match.groupValues[2].takeIf(String::isNotBlank)
            ?.split('.')
            ?.takeIf { identifiers -> identifiers.all { it.isNotBlank() } }
            ?: emptyList()
        return ComparableVersion(major, minor, patch, preRelease)
    }

    private fun String.trimLeadingZeros(): String = trimStart('0').ifEmpty { "0" }

    private data class ComparableVersion(
        val major: String,
        val minor: String,
        val patch: String,
        val preRelease: List<String>,
    ) : Comparable<ComparableVersion> {
        override fun compareTo(other: ComparableVersion): Int {
            compareNumeric(major, other.major).takeIf { it != 0 }?.let { return it }
            compareNumeric(minor, other.minor).takeIf { it != 0 }?.let { return it }
            compareNumeric(patch, other.patch).takeIf { it != 0 }?.let { return it }
            if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0
            if (preRelease.isEmpty()) return 1
            if (other.preRelease.isEmpty()) return -1
            for (index in 0 until maxOf(preRelease.size, other.preRelease.size)) {
                val left = preRelease.getOrNull(index) ?: return -1
                val right = other.preRelease.getOrNull(index) ?: return 1
                if (left == right) continue
                val leftNumeric = left.all(Char::isDigit)
                val rightNumeric = right.all(Char::isDigit)
                if (leftNumeric && rightNumeric) {
                    compareNumeric(left.trimLeadingZeros(), right.trimLeadingZeros())
                        .takeIf { it != 0 }?.let { return it }
                    continue
                }
                if (leftNumeric != rightNumeric) return if (leftNumeric) -1 else 1
                return left.compareTo(right)
            }
            return 0
        }
    }

    private fun compareNumeric(left: String, right: String): Int {
        val leftParts = left.split(".")
        val rightParts = right.split(".")
        val maxSize = maxOf(leftParts.size, rightParts.size)
        for (i in 0 until maxSize) {
            val l = leftParts.getOrElse(i) { "0" }.trimLeadingZeros()
            val r = rightParts.getOrElse(i) { "0" }.trimLeadingZeros()
            val cmp = when {
                l.length != r.length -> l.length.compareTo(r.length)
                else -> l.compareTo(r)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    private val CODENAME_REGEX = Regex(
        """^([A-Za-z]+)[-_ ]+(\d+(?:\.\d+)*)$""",
    )
    private val CODENAME_CANDIDATE_REGEX = Regex(
        """\b([A-Za-z]{3,})[-_ ]+(\d+(?:\.\d+)*)\b""",
    )
    private val VERSION_REGEX = Regex(
        """(?i)^v?(\d+(?:\.\d+){0,2})(?:-([0-9a-z-]+(?:\.[0-9a-z-]+)*))?(?:\+[0-9a-z-]+(?:\.[0-9a-z-]+)*)?$""",
    )
    private val VERSION_CANDIDATE_REGEX = Regex(
        """(?i)(?:^|[^0-9a-z])v?(\d+(?:\.\d+){1,2}(?:-[0-9a-z-]+(?:\.[0-9a-z-]+)*)?)(?=$|[^0-9a-z])""",
    )
}

internal fun shouldRunAutomaticUpdateCheck(
    lastSuccessfulWallTimeMs: Long,
    nowWallTimeMs: Long,
    lastFailureElapsedTimeMs: Long?,
    nowElapsedTimeMs: Long,
    successIntervalMs: Long,
    failureBackoffMs: Long,
): Boolean {
    val failureAge = lastFailureElapsedTimeMs?.let { nowElapsedTimeMs - it }
    if (failureAge != null && failureAge in 0 until failureBackoffMs) return false
    return nowWallTimeMs - lastSuccessfulWallTimeMs !in 0 until successIntervalMs
}
