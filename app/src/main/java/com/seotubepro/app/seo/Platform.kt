package com.seotubepro.app.seo

/**
 * Platform rules used by the scorer and the generator.
 * Limits come from the research report (platform help pages and 2025-2026 announcements).
 */
enum class Platform(
    val label: String,
    /** Hard title limit, or null when the platform has no separate title field. */
    val titleMax: Int?,
    /** Caption / description character limit. */
    val captionMax: Int,
    /** Recommended hashtag range. */
    val hashtagMin: Int,
    val hashtagMax: Int,
    /** Characters shown before "more", where the keyword and hook must sit. */
    val previewChars: Int,
) {
    YOUTUBE("YouTube", 100, 5000, 1, 5, 150),
    YOUTUBE_SHORTS("YT Shorts", 100, 5000, 1, 3, 100),
    TIKTOK("TikTok", null, 4000, 3, 5, 90),
    INSTAGRAM("Instagram", null, 2200, 3, 5, 125),
    FACEBOOK("Facebook", null, 63206, 1, 3, 120);

    val isYouTube: Boolean get() = this == YOUTUBE || this == YOUTUBE_SHORTS

    /** Instagram rejects more than 5 hashtags (Dec 2025); YouTube ignores all hashtags above 60. */
    val hashtagHardMax: Int?
        get() = when (this) {
            INSTAGRAM -> 5
            YOUTUBE, YOUTUBE_SHORTS -> 60
            else -> null
        }

    companion object {
        /** Guesses the platform from a pasted link. */
        fun fromUrl(url: String): Platform? {
            val u = url.lowercase()
            return when {
                "youtube.com/shorts/" in u -> YOUTUBE_SHORTS
                "youtube.com" in u || "youtu.be" in u -> YOUTUBE
                "tiktok.com" in u -> TIKTOK
                "instagram.com" in u || "instagr.am" in u -> INSTAGRAM
                "facebook.com" in u || "fb.watch" in u || "fb.com" in u -> FACEBOOK
                else -> null
            }
        }
    }
}
