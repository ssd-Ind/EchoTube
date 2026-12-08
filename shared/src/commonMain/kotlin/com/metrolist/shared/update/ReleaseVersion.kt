package com.metrolist.shared.update

const val ECHOTUBE_GITHUB_REPO = "ssd-Ind/EchoTube"
const val ECHOTUBE_RELEASES_API_URL = "https://api.github.com/repos/$ECHOTUBE_GITHUB_REPO/releases?per_page=50"
const val ECHOTUBE_LATEST_RELEASE_API_URL = "https://api.github.com/repos/$ECHOTUBE_GITHUB_REPO/releases/latest"
const val ECHOTUBE_NIGHTLY_RELEASE_API_URL = "https://api.github.com/repos/$ECHOTUBE_GITHUB_REPO/releases/tags/$NIGHTLY_TAG"

/** Strips the leading `v` and optional `-echotube` tag suffix from a GitHub release tag. */
fun normalizeReleaseTagVersion(tagName: String): String =
    tagName.removePrefix("v").removeSuffix("-echotube")

data class ReleaseVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val prerelease: List<String>,
) : Comparable<ReleaseVersion> {
    override fun compareTo(other: ReleaseVersion): Int {
        major.compareTo(other.major).takeIf { it != 0 }?.let { return it }
        minor.compareTo(other.minor).takeIf { it != 0 }?.let { return it }
        patch.compareTo(other.patch).takeIf { it != 0 }?.let { return it }
        if (prerelease.isEmpty() && other.prerelease.isNotEmpty()) return 1
        if (prerelease.isNotEmpty() && other.prerelease.isEmpty()) return -1
        repeat(maxOf(prerelease.size, other.prerelease.size)) { index ->
            val left = prerelease.getOrNull(index) ?: return -1
            val right = other.prerelease.getOrNull(index) ?: return 1
            val leftNumber = left.toIntOrNull()
            val rightNumber = right.toIntOrNull()
            val comparison =
                when {
                    leftNumber != null && rightNumber != null -> leftNumber.compareTo(rightNumber)
                    leftNumber != null -> -1
                    rightNumber != null -> 1
                    else -> left.compareTo(right)
                }
            if (comparison != 0) return comparison
        }
        return 0
    }

    companion object {
        private val pattern = Regex("^v?(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)(?:-([0-9A-Za-z.-]+))?(?:\\+[0-9A-Za-z.-]+)?$")

        fun parse(value: String): ReleaseVersion? {
            val match = pattern.matchEntire(value) ?: return null
            return ReleaseVersion(
                major = match.groupValues[1].toIntOrNull() ?: return null,
                minor = match.groupValues[2].toIntOrNull() ?: return null,
                patch = match.groupValues[3].toIntOrNull() ?: return null,
                prerelease =
                    match.groupValues[4]
                        .takeIf(String::isNotEmpty)
                        ?.replace(Regex("(?i)^(alpha|beta|rc)([0-9]+)(?=\\.|$)"), "$1.$2")
                        ?.split('.')
                        .orEmpty(),
            )
        }
    }
}
