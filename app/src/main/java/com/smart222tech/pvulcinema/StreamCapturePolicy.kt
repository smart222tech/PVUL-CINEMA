package com.smart222tech.pvulcinema

/** Allowlist boundary for public, authorized provider pages. */
internal object StreamCapturePolicy {
    private val allowedHosts = setOf("ardmediathek.de","zdf.de","arte.tv","3sat.de","phoenix.de","kika.de","media.ccc.de","archive.org")
    fun isAllowedPage(host: String?): Boolean {
        val value = host?.lowercase()?.trim('.') ?: return false
        return allowedHosts.any { value == it || value.endsWith(".$it") }
    }
    fun manifestMime(url: String): String? {
        val path = runCatching { android.net.Uri.parse(url).path.orEmpty().lowercase() }.getOrDefault("")
        return when { path.endsWith(".m3u8") -> "application/x-mpegURL"; path.endsWith(".mpd") -> "application/dash+xml"; else -> null }
    }
}
