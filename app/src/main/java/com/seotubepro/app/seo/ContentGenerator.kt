package com.seotubepro.app.seo

import kotlin.math.abs

enum class Tone(val label: String) { INFORMATIVE("Informative"), FUN("Fun"), HYPE("Hype") }

data class GenerateRequest(
    val platform: Platform,
    val topic: String,
    val keyword: String,
    val extraKeywords: List<String> = emptyList(),
    val tone: Tone = Tone.INFORMATIVE,
    /** Changes which templates are picked, so "Regenerate" gives new options. */
    val variant: Int = 0,
)

data class GeneratedContent(
    val titles: List<String>,
    val description: String,
    val hashtags: List<String>,
    val tags: List<String>,
    val hooks: List<String>,
    val altText: String?,
    val thumbnailTexts: List<String>,
)

/**
 * Offline, template-based generator. Every output already follows the platform rules
 * (length limits, keyword first, hashtag counts), so it scores well in [SeoScorer].
 */
object ContentGenerator {

    fun generate(req: GenerateRequest): GeneratedContent {
        val keyword = req.keyword.trim().ifEmpty { req.topic.trim() }
        val topic = req.topic.trim().ifEmpty { keyword }
        val acronyms = acronymsOf(listOf(req.topic, req.keyword) + req.extraKeywords)
        val k = smartCase(keyword, acronyms)
        val t = topic.trim()
        val seed = abs((keyword + topic).lowercase().hashCode()) + req.variant * 7

        val titles = pick(titleTemplates(req.tone), seed, 5).map { fill(it, k, t) }
            .map { limit(it, req.platform.titleMax ?: 100) }
            .distinct()
        val hashtags = hashtags(req, keyword, topic, acronyms)
        val hooks = pick(hookTemplates(req.tone), seed + 3, 4).map { fill(it, k, t) }
        val tags = if (req.platform.isYouTube) tags(keyword, topic, req.extraKeywords) else emptyList()
        val description = if (req.platform.isYouTube) youTubeDescription(req, k, t, hashtags)
        else caption(req, k, t, hashtags, hooks.first())
        val altText = if (req.platform == Platform.INSTAGRAM || req.platform == Platform.FACEBOOK)
            limit("Video about $t: $k explained with examples and tips.", 125) else null
        val thumbs = listOf(
            k.uppercase().take(24),
            "${k.split(" ").first().uppercase()} SECRETS",
            "DON'T DO THIS!",
            "BEST ${k.uppercase()}".take(24),
        ).distinct()
        return GeneratedContent(titles, description, hashtags, tags, hooks, altText, thumbs)
    }

    // ------------------------------------------------------------------ parts

    private fun titleTemplates(tone: Tone): List<String> = when (tone) {
        Tone.INFORMATIVE -> listOf(
            "{K}: Complete Guide for Beginners",
            "{K} Explained in Under 10 Minutes",
            "{K} - 7 Tips Nobody Tells You",
            "How to Master {K} (Step by Step)",
            "{K}: Everything You Need to Know",
            "{K} Tutorial: From Zero to Pro",
            "Best {K} Tips That Actually Work",
        )
        Tone.FUN -> listOf(
            "{K} But Everything Goes Wrong",
            "I Tried {K} For 7 Days...",
            "{K} - You Won't Believe This!",
            "Funniest {K} Moments Ever",
            "{K} Challenge (Gone Crazy)",
            "Rating Every {K} Trick I Found",
            "{K}: Expectation vs Reality",
        )
        Tone.HYPE -> listOf(
            "{K} Is INSANE! (Must Watch)",
            "{K}: The Secret Pros Don't Share",
            "This {K} Trick Changes Everything",
            "{K} - Top 10 Mind-Blowing Facts",
            "Why Everyone Is Talking About {K}",
            "{K} Like a PRO in 5 Minutes",
            "Stop! Watch This Before {K}",
        )
    }

    private fun hookTemplates(tone: Tone): List<String> = when (tone) {
        Tone.INFORMATIVE -> listOf(
            "Here's the fastest way to understand {K}.",
            "3 {K} mistakes almost everyone makes.",
            "If you care about {T}, save this.",
            "Most people get {K} wrong. Here's why.",
            "Everything about {K} in 60 seconds.",
        )
        Tone.FUN -> listOf(
            "POV: you just discovered {K}.",
            "Nobody warned me about {K}...",
            "Wait for the end, {K} gets crazy.",
            "Rating {K} so you don't have to.",
            "Tell me you love {T} without telling me.",
        )
        Tone.HYPE -> listOf(
            "Stop scrolling: this {K} tip is huge.",
            "This {K} secret blew my mind.",
            "You're doing {K} wrong. Watch this.",
            "The #1 {K} hack right now.",
            "Don't skip this if you're into {T}.",
        )
    }

    private fun youTubeDescription(req: GenerateRequest, k: String, t: String, hashtags: List<String>): String {
        val shorts = req.platform == Platform.YOUTUBE_SHORTS
        val tags3 = hashtags.take(3).joinToString(" ")
        if (shorts) {
            return limit(
                "$k in seconds! Quick $t tips you can use today.\n\n" +
                    "Follow for more $k shorts. Which tip helped you most? Comment below!\n\n$tags3",
                req.platform.captionMax,
            )
        }
        val extras = req.extraKeywords.filter { it.isNotBlank() }.joinToString(", ")
        return limit(
            """
            $k: in this video you'll learn everything about $t, step by step, with real examples.

            Whether you're a beginner or already know the basics of $k, these tips will save you time and help you get better results${if (extras.isNotEmpty()) " (also covering $extras)" else ""}.

            In this video:
            - What $k is and why it matters
            - The most common $k mistakes
            - Pro tips you can use today

            Chapters:
            0:00 Intro
            0:30 What is $k
            2:00 Common mistakes
            4:00 Pro tips
            6:00 Final thoughts

            Subscribe for more $t videos and turn on notifications.
            Which tip will you try first? Tell me in the comments!

            Links:
            Instagram: https://instagram.com/yourname
            More videos: https://youtube.com/@yourchannel

            $tags3
            """.trimIndent(),
            req.platform.captionMax,
        )
    }

    private fun caption(req: GenerateRequest, k: String, t: String, hashtags: List<String>, hook: String): String {
        val cta = when (req.platform) {
            Platform.INSTAGRAM -> "Save this for later and send it to a friend who needs it!"
            Platform.TIKTOK -> "Follow for part 2. Which tip was best? Comment below!"
            else -> "What do you think? Share your thoughts in the comments!"
        }
        return limit(
            "$hook\n\n$k made simple: quick $t tips you can try today.\n\n$cta\n\n${hashtags.joinToString(" ")}",
            req.platform.captionMax,
        )
    }

    private val weakWords = setOf("tips", "tip", "the", "and", "for", "how", "with", "best", "video", "videos", "new")

    private fun acronymsOf(texts: List<String>): Set<String> =
        texts.flatMap { it.split(Regex("""[^\p{L}\p{N}]+""")) }
            .filter { w -> w.length in 2..5 && w.any { it.isLetter() } && w.filter { it.isLetter() }.all { it.isUpperCase() } }
            .map { it.lowercase() }
            .toSet()

    /** Title-cases words but keeps acronyms the user typed in capitals (GTA, PUBG, AI). */
    private fun smartCase(text: String, acronyms: Set<String>): String =
        text.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }.joinToString(" ") { w ->
            if (w.lowercase() in acronyms) w.uppercase() else w.replaceFirstChar { it.uppercaseChar() }
        }

    private fun tag(text: String, acronyms: Set<String>): String? {
        val parts = SeoText.words(text)
        if (parts.isEmpty()) return null
        val body = parts.joinToString("") { p -> if (p in acronyms) p.uppercase() else p.replaceFirstChar { it.uppercaseChar() } }
        return if (body.length > 1) "#$body" else null
    }

    private fun hashtags(req: GenerateRequest, keyword: String, topic: String, acronyms: Set<String>): List<String> {
        val candidates = mutableListOf<String>()
        tag(keyword, acronyms)?.let { candidates += it }
        tag(topic, acronyms)?.let { candidates += it }
        req.extraKeywords.forEach { e -> tag(e, acronyms)?.let { candidates += it } }
        val kwWords = SeoText.words(keyword)
        if (kwWords.size >= 3) tag(kwWords.take(2).joinToString(" "), acronyms)?.let { candidates += it }
        kwWords.filter { it.length >= 3 && it !in weakWords }.forEach { w -> tag(w, acronyms)?.let { candidates += it } }
        if (kwWords.none { it.startsWith("tip") }) tag("$keyword tips", acronyms)?.let { candidates += it }
        when (req.platform) {
            Platform.YOUTUBE_SHORTS -> candidates.add(1.coerceAtMost(candidates.size), "#Shorts")
            Platform.TIKTOK -> candidates += "#LearnOnTikTok"
            Platform.INSTAGRAM -> candidates += "#Reels"
            else -> Unit
        }
        val unique = candidates.distinctBy { it.lowercase() }.filter { it.length <= 40 }
        return unique.take(req.platform.hashtagMax)
    }

    private fun tags(keyword: String, topic: String, extras: List<String>): List<String> {
        val kw = keyword.trim().lowercase()
        val list = mutableListOf(
            kw,
            "$kw tutorial",
            "how to $kw",
            "$kw tips",
            "$kw for beginners",
            topic.trim().lowercase(),
            kw.replace(" ", ""),
        )
        list += extras.map { it.trim().lowercase() }
        list += SeoText.words(kw).filter { it.length >= 3 }
        val unique = list.filter { it.isNotBlank() }.distinct()
        // Keep total under YouTube's 500-character tag limit.
        val out = mutableListOf<String>()
        var total = 0
        for (tag in unique) {
            val add = tag.length + if (out.isEmpty()) 0 else 1
            if (total + add > 480) break
            out += tag; total += add
        }
        return out
    }

    // ---------------------------------------------------------------- helpers

    private fun <T> pick(list: List<T>, seed: Int, n: Int): List<T> {
        val start = seed % list.size
        return List(minOf(n, list.size)) { list[(start + it) % list.size] }
    }

    private fun fill(template: String, k: String, t: String) =
        template.replace("{K}", k).replace("{T}", t)

    private fun limit(text: String, max: Int): String =
        if (text.length <= max) text else text.take(max - 1).trimEnd() + "…"
}
