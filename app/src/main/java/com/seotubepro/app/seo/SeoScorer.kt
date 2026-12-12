package com.seotubepro.app.seo

import kotlin.math.min
import kotlin.math.roundToInt

/** Things the creator confirms by hand, because no API exposes them. */
enum class SelfCheck(val label: String) {
    KEYWORD_ON_SCREEN("Keyword shown as on-screen text"),
    KEYWORD_SPOKEN("Keyword spoken in the first seconds"),
    CAPTIONS_ON("Auto-captions / subtitles turned on"),
    VERTICAL("Video is vertical (9:16)"),
    ORIGINAL("My own video, no other app's watermark"),
    ORIGINAL_AUDIO("Original or trending audio"),
    POSTED_ACTIVE_TIME("Posted when my audience is active"),
    CONSISTENT("I post 3-5 times a week"),
}

data class VideoInput(
    val platform: Platform,
    val keyword: String = "",
    val title: String = "",
    val description: String = "",
    val tags: List<String> = emptyList(),
    val durationSeconds: Int? = null,
    val hasCustomThumbnail: Boolean? = null,
    val hasCaptions: Boolean? = null,
    val isHd: Boolean? = null,
    val views: Long? = null,
    val likes: Long? = null,
    val comments: Long? = null,
    val checks: Set<SelfCheck> = emptySet(),
)

enum class Status { GOOD, OK, BAD }

data class ScoreItem(
    val name: String,
    val earned: Double,
    val max: Int,
    val tips: List<String>,
) {
    val ratio: Double get() = if (max == 0) 0.0 else earned / max
    val status: Status
        get() = when {
            ratio >= 0.8 -> Status.GOOD
            ratio >= 0.4 -> Status.OK
            else -> Status.BAD
        }
}

data class ScoreResult(
    val score: Int,
    val items: List<ScoreItem>,
    val includesEngagement: Boolean,
) {
    val label: String
        get() = when {
            score >= 85 -> "Excellent"
            score >= 70 -> "Good"
            score >= 50 -> "Needs work"
            else -> "Weak"
        }
    val scoreName: String get() = if (includesEngagement) "SEO score" else "Optimization score"
}

/**
 * Scores a video's SEO from 0 to 100.
 * Weights follow the rubric in the research report. Factors without data are left out and the
 * rest is rescaled to 100, so the number stays honest.
 */
object SeoScorer {

    fun score(input: VideoInput): ScoreResult {
        val items = if (input.platform.isYouTube) youTubeItems(input) else shortFormItems(input)
        val maxSum = items.sumOf { it.max }
        val earned = items.sumOf { it.earned }
        val score = if (maxSum == 0) 0 else (earned / maxSum * 100).roundToInt().coerceIn(0, 100)
        return ScoreResult(score, items, items.any { it.name == ENGAGEMENT })
    }

    const val ENGAGEMENT = "Engagement (estimate)"

    // ---------------------------------------------------------------- YouTube

    private fun youTubeItems(i: VideoInput): List<ScoreItem> {
        val list = mutableListOf<ScoreItem>()
        val shorts = i.platform == Platform.YOUTUBE_SHORTS
        list += ytTitle(i)
        list += ytDescription(i)
        list += hashtagsItem(i, SeoText.extractHashtags(i.title + "\n" + i.description).size, 5)
        list += ytTags(i)
        i.hasCustomThumbnail?.let { has ->
            list += ScoreItem(
                "Thumbnail", if (has) 7.0 else 0.0, 7,
                if (has) listOf("Custom HD thumbnail found.")
                else listOf("Upload a custom 16:9 thumbnail (1280x720 or bigger) with a clear face or 3-4 big words."),
            )
        }
        val longForm = !shorts && (i.durationSeconds == null || i.durationSeconds >= 120)
        if (longForm) list += ytChapters(i)
        i.hasCaptions?.let { has ->
            list += ScoreItem(
                "Captions", if (has) 5.0 else 0.0, 5,
                if (has) listOf("Captions are available.")
                else listOf("Upload or correct captions so YouTube can read your spoken keywords."),
            )
        }
        ytFormat(i, shorts)?.let { list += it }
        engagement(i, 35, likeTarget = 0.04, commentTarget = 0.005)?.let { list += it }
        return list
    }

    private fun ytTitle(i: VideoInput): ScoreItem {
        val t = i.title.trim()
        val tips = mutableListOf<String>()
        var pts = 0.0
        if (t.isEmpty()) return ScoreItem("Title", 0.0, 15, listOf("Add a title (up to 100 characters)."))
        when {
            t.length in 20..100 -> pts += 5
            t.length in 10..19 -> { pts += 2; tips += "Title is short (${t.length} chars). Aim for 40-70 characters." }
            t.length > 100 -> tips += "Title is over YouTube's 100-character limit."
            else -> tips += "Title is very short. Aim for 40-70 characters."
        }
        if (i.keyword.isBlank()) {
            pts += 4
            tips += "Add a focus keyword to check keyword placement."
        } else if (SeoText.containsKeyword(t, i.keyword)) {
            pts += 5
            if (SeoText.keywordWithin(t, i.keyword, 60)) pts += 3
            else tips += "Move \"${i.keyword}\" into the first 60 characters so it isn't cut off."
        } else {
            tips += "Put your focus keyword \"${i.keyword}\" in the title."
        }
        if (SeoText.upperRatio(t) < 0.6) pts += 2 else tips += "Avoid ALL CAPS titles; they look like clickbait."
        if (tips.isEmpty()) tips += "Great title: right length and keyword early."
        return ScoreItem("Title", pts, 15, tips)
    }

    private fun ytDescription(i: VideoInput): ScoreItem {
        val d = i.description.trim()
        val tips = mutableListOf<String>()
        var pts = 0.0
        if (d.isEmpty()) return ScoreItem("Description", 0.0, 15, listOf("Write a description: 250+ words with your keyword in the first 2 lines."))
        val wordCount = SeoText.words(d).size
        when {
            wordCount >= 250 -> pts += 6
            wordCount >= 100 -> { pts += 4; tips += "Description has $wordCount words. 250+ words helps YouTube understand the video." }
            wordCount >= 30 -> { pts += 2; tips += "Description is short ($wordCount words). Aim for 250+." }
            else -> tips += "Description is very short. Aim for 250+ words."
        }
        if (d.length > 5000) tips += "Description is over the 5,000-character limit."
        if (i.keyword.isBlank()) {
            pts += 2
        } else if (SeoText.keywordWithin(d, i.keyword, 150)) {
            pts += 5
        } else if (SeoText.containsKeyword(d, i.keyword)) {
            pts += 2; tips += "Move \"${i.keyword}\" into the first 2 lines (shown before \"Show more\")."
        } else {
            tips += "Use your keyword \"${i.keyword}\" in the first 2 lines of the description."
        }
        if (Regex("""https?://""").containsMatchIn(d)) pts += 2 else tips += "Add useful links (social, related videos, playlist)."
        if (d.lines().count { it.isNotBlank() } >= 3) pts += 2 else tips += "Split the description into short paragraphs."
        if (tips.isEmpty()) tips += "Strong description."
        return ScoreItem("Description", pts, 15, tips)
    }

    private fun ytTags(i: VideoInput): ScoreItem {
        val tags = i.tags.map { it.trim() }.filter { it.isNotEmpty() }
        val tips = mutableListOf<String>()
        var pts = 0.0
        if (tags.isEmpty()) {
            return ScoreItem("Tags", 0.0, 3, listOf("Add a few tags, including common misspellings. YouTube says tags play a minimal role."))
        }
        pts += 1
        if (i.keyword.isBlank() || tags.any { SeoText.containsKeyword(it, i.keyword) }) pts += 1
        else tips += "Add your keyword \"${i.keyword}\" as a tag."
        val totalChars = tags.sumOf { it.length } + (tags.size - 1)
        if (tags.size >= 5 && totalChars <= 500) pts += 1
        else if (totalChars > 500) tips += "Tags are over 500 characters; YouTube will reject them."
        else tips += "Use 5-15 tags."
        if (tips.isEmpty()) tips += "Tags look good."
        return ScoreItem("Tags", pts, 3, tips)
    }

    private fun ytChapters(i: VideoInput): ScoreItem {
        val c = SeoText.checkChapters(i.description)
        return when {
            c.valid -> ScoreItem("Chapters", 5.0, 5, listOf("${c.found} valid chapters found."))
            c.found > 0 -> ScoreItem("Chapters", 2.0, 5, listOf("Chapters not valid: ${c.problem}."))
            else -> ScoreItem("Chapters", 0.0, 5, listOf("Add chapters: start at 0:00, at least 3 timestamps, each 10+ seconds. Put keywords in chapter names."))
        }
    }

    private fun ytFormat(i: VideoInput, shorts: Boolean): ScoreItem? {
        val d = i.durationSeconds ?: return null
        val tips = mutableListOf<String>()
        var pts: Double
        if (shorts) {
            pts = if (d <= 180) 10.0 else 2.0
            if (d > 180) tips += "Shorts can be at most 3 minutes and vertical."
            else if (d > 60) tips += "Shorts over 1 minute are blocked if they get a copyright claim. Keep music clean."
        } else {
            pts = if (d >= 60) 10.0 else 6.0
            if (d < 60) tips += "Very short for a long-form video. Consider posting it as a Short."
            if (i.isHd == false) { pts -= 4; tips += "Upload in HD (1080p or higher)." }
        }
        if (tips.isEmpty()) tips += "Format fits the platform."
        return ScoreItem("Format", pts.coerceAtLeast(0.0), 10, tips)
    }

    // ------------------------------------------------- TikTok / Instagram / FB

    private fun shortFormItems(i: VideoInput): List<ScoreItem> {
        val p = i.platform
        val caption = i.description.trim()
        val list = mutableListOf<ScoreItem>()

        // Caption hook + keyword (20)
        run {
            val tips = mutableListOf<String>()
            var pts = 0.0
            if (caption.isEmpty()) {
                tips += "Write a caption. Put a hook and your keyword in the first ${p.previewChars} characters."
            } else {
                if (i.keyword.isBlank()) {
                    pts += 7; tips += "Add a focus keyword to check its placement."
                } else if (SeoText.keywordWithin(caption, i.keyword, p.previewChars)) {
                    pts += 14
                } else if (SeoText.containsKeyword(caption, i.keyword)) {
                    pts += 7; tips += "Move \"${i.keyword}\" into the first ${p.previewChars} characters (shown before \"more\")."
                } else {
                    tips += "Use your keyword \"${i.keyword}\" early in the caption; ${p.label} search reads captions."
                }
                val firstLine = caption.lines().first().trim()
                if (firstLine.length in 15..p.previewChars) pts += 6
                else tips += "Make the first line a short hook (15-${p.previewChars} characters)."
            }
            if (tips.isEmpty()) tips += "Strong hook with the keyword up front."
            list += ScoreItem("Caption hook + keyword", pts, 20, tips)
        }

        list += hashtagsItem(i, SeoText.extractHashtags(caption).size, 15)

        // Caption length (5)
        run {
            val len = caption.length
            val item = when {
                len > p.captionMax -> ScoreItem("Caption length", 0.0, 5, listOf("Caption is over ${p.label}'s ${p.captionMax}-character limit."))
                len >= 30 -> ScoreItem("Caption length", 5.0, 5, listOf("Length is fine ($len characters)."))
                len > 0 -> ScoreItem("Caption length", 2.0, 5, listOf("Caption is very short. Add a sentence with your keyword."))
                else -> ScoreItem("Caption length", 0.0, 5, listOf("Caption is empty."))
            }
            list += item
        }

        // Keyword in the video itself (15)
        run {
            var pts = 0.0
            val tips = mutableListOf<String>()
            if (SelfCheck.KEYWORD_ON_SCREEN in i.checks) pts += 6 else tips += "Show the keyword as on-screen text in the opening."
            if (SelfCheck.KEYWORD_SPOKEN in i.checks) pts += 5 else tips += "Say the keyword out loud in the first seconds."
            if (SelfCheck.CAPTIONS_ON in i.checks) pts += 4 else tips += "Turn on auto-captions so spoken words are indexed."
            if (tips.isEmpty()) tips += "The platform can read your keyword from the video."
            list += ScoreItem("Keyword in video", pts, 15, tips)
        }

        // Format (10)
        run {
            var pts = 0.0
            val tips = mutableListOf<String>()
            if (SelfCheck.VERTICAL in i.checks) pts += 5 else tips += "Use vertical 9:16 video."
            val d = i.durationSeconds
            if (d == null) {
                pts += 3; tips += "Add the video length to check it."
            } else {
                val fits = when (p) {
                    Platform.TIKTOK -> d in 15..600
                    Platform.INSTAGRAM -> d <= 180
                    Platform.FACEBOOK -> d <= 90
                    else -> true
                }
                if (fits) pts += 5 else {
                    pts += 2
                    tips += when (p) {
                        Platform.INSTAGRAM -> "Reels up to 3 minutes can be recommended to non-followers."
                        Platform.FACEBOOK -> "Reels under 90 seconds can show in more places."
                        else -> "Very short or very long videos are harder to finish. Match length to the content."
                    }
                }
            }
            if (tips.isEmpty()) tips += "Format fits ${p.label}."
            list += ScoreItem("Format", pts, 10, tips)
        }

        // Originality (10)
        run {
            var pts = 0.0
            val tips = mutableListOf<String>()
            if (SelfCheck.ORIGINAL in i.checks) pts += 6 else tips += "Reposts and other apps' watermarks get less reach. Post original video."
            if (SelfCheck.ORIGINAL_AUDIO in i.checks) pts += 4 else tips += "Use original or trending audio."
            if (tips.isEmpty()) tips += "Original content gets the most distribution."
            list += ScoreItem("Originality", pts, 10, tips)
        }

        // Call to action (5)
        run {
            val cta = Regex(
                """\?|\b(comment|share|save|follow|tag|send|subscribe|link in bio|let me know|kya|batao)\b""",
                RegexOption.IGNORE_CASE,
            ).containsMatchIn(caption)
            list += ScoreItem(
                "Call to action", if (cta) 5.0 else 0.0, 5,
                listOf(if (cta) "Caption invites interaction." else "Ask a question or give a reason to save/share."),
            )
        }

        // Posting habits (5)
        run {
            var pts = 0.0
            val tips = mutableListOf<String>()
            if (SelfCheck.POSTED_ACTIVE_TIME in i.checks) pts += 3 else tips += "Post when your audience is online (check your analytics)."
            if (SelfCheck.CONSISTENT in i.checks) pts += 2 else tips += "Post 3-5 times a week."
            if (tips.isEmpty()) tips += "Good posting habits."
            list += ScoreItem("Posting habits", pts, 5, tips)
        }

        engagement(i, 15, likeTarget = 0.05, commentTarget = 0.005)?.let { list += it }
        return list
    }

    // ---------------------------------------------------------------- shared

    private fun hashtagsItem(i: VideoInput, count: Int, max: Int): ScoreItem {
        val p = i.platform
        val hard = p.hashtagHardMax
        val tips = mutableListOf<String>()
        val ratio = when {
            hard != null && count > hard -> {
                tips += if (p == Platform.INSTAGRAM) "Instagram allows at most 5 hashtags."
                else "More than 60 hashtags: YouTube ignores all of them."
                0.0
            }
            count == 0 -> { tips += "Add ${p.hashtagMin}-${p.hashtagMax} relevant hashtags."; if (p.isYouTube) 0.2 else 0.0 }
            count < p.hashtagMin -> { tips += "Use ${p.hashtagMin}-${p.hashtagMax} hashtags."; 0.6 }
            count <= p.hashtagMax -> 1.0
            count <= p.hashtagMax * 2 -> { tips += "$count hashtags is a lot. ${p.hashtagMin}-${p.hashtagMax} focused hashtags work better."; 0.6 }
            else -> { tips += "Too many hashtags ($count). Use ${p.hashtagMin}-${p.hashtagMax}."; 0.25 }
        }
        if (tips.isEmpty()) tips += "$count hashtags: right amount."
        return ScoreItem("Hashtags", ratio * max, max, tips)
    }

    private fun engagement(i: VideoInput, max: Int, likeTarget: Double, commentTarget: Double): ScoreItem? {
        val views = i.views ?: return null
        if (views <= 0) return null
        val tips = mutableListOf<String>()
        val commentShare = if (i.likes == null) 1.0 else 10.0 / 35.0
        val likeMax = max * (1 - commentShare)
        val commentMax = max * commentShare
        var pts = 0.0
        i.likes?.let { likes ->
            val rate = likes.toDouble() / views
            pts += min(1.0, rate / likeTarget) * likeMax
            tips += "Like rate ${pct(rate)} (target ${pct(likeTarget)})."
        }
        val comments = i.comments
        if (comments != null) {
            val rate = comments.toDouble() / views
            pts += min(1.0, rate / commentTarget) * commentMax
            tips += "Comment rate ${pct(rate)} (target ${pct(commentTarget)})."
        } else {
            tips += "Comment count not available."
        }
        tips += "Estimate from public numbers. Compare with your own recent videos."
        return ScoreItem(ENGAGEMENT, pts, max, tips)
    }

    private fun pct(v: Double): String = "%.2f%%".format(v * 100)
}
