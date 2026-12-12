package com.seotubepro.app.seo

data class ChecklistItem(val title: String, val detail: String, val official: Boolean)

/** Per-platform SEO checklists, taken from the research report (Dec 2026). */
object Checklists {

    fun forPlatform(p: Platform): List<ChecklistItem> = when (p) {
        Platform.YOUTUBE -> youtube
        Platform.YOUTUBE_SHORTS -> shorts
        Platform.TIKTOK -> tiktok
        Platform.INSTAGRAM -> instagram
        Platform.FACEBOOK -> facebook
    }

    fun summary(p: Platform): String = when (p) {
        Platform.YOUTUBE, Platform.YOUTUBE_SHORTS ->
            "YouTube ranks search on relevance (title, tags, description, video content), engagement (especially watch time) and channel quality."
        Platform.TIKTOK ->
            "TikTok predicts likes, shares, comments, follows, finishes and watch time. Captions, sound, hashtags and length are also used."
        Platform.INSTAGRAM ->
            "Instagram's top signals are watch time, likes per reach and sends (DM shares) per reach. Original content gets more reach."
        Platform.FACEBOOK ->
            "Facebook ranks video on originality, retention, returning viewers and engagement. Unoriginal reposts are pushed down."
    }

    private val youtube = listOf(
        ChecklistItem("Title up to 100 characters", "Put the main keyword in the first 60 characters so it isn't cut off.", true),
        ChecklistItem("Description up to 5,000 characters", "Keyword in the first 2 lines; aim for 250+ words; unique for every video.", true),
        ChecklistItem("1-2 main keywords", "Use them in both title and description. Find them with the Research tab or Keyword Planner.", true),
        ChecklistItem("Hashtags: 3-5", "Up to 3 show above the title. More than 60 and YouTube ignores all of them.", true),
        ChecklistItem("Tags are minor", "Tags mainly help with misspellings. Keep under 500 characters.", true),
        ChecklistItem("Custom thumbnail", "16:9, at least 640 px wide (1280x720+ recommended), JPG/PNG. Clear face or 3-4 big words.", true),
        ChecklistItem("Chapters", "Start at 0:00, at least 3 timestamps, each chapter 10+ seconds. Keywords in chapter names.", true),
        ChecklistItem("Captions", "Upload or correct captions so spoken keywords are indexed accurately.", false),
        ChecklistItem("Strong first 30 seconds", "Watch time is a key signal. Deliver what the title promises right away.", false),
        ChecklistItem("End screens and playlists", "Keep viewers watching your next video.", false),
        ChecklistItem("Stay in one niche", "YouTube looks for channels with expertise and authority on a topic.", true),
    )

    private val shorts = listOf(
        ChecklistItem("Vertical or square, up to 3 minutes", "Wider videos are treated as long-form.", true),
        ChecklistItem("Copyright-safe music over 1 minute", "Shorts over 1 minute with a Content ID claim are blocked.", true),
        ChecklistItem("Hook in the first 2 seconds", "Shorts viewers decide instantly whether to keep watching.", false),
        ChecklistItem("Keyword in title", "Shorts titles show in search; keep them short and keyword-first.", false),
        ChecklistItem("1-3 hashtags", "Use specific hashtags; over 60 means all are ignored.", true),
        ChecklistItem("Loop-friendly ending", "Rewatches increase watch time.", false),
    )

    private val tiktok = listOf(
        ChecklistItem("Caption up to 4,000 characters", "Only about 80-100 characters show before \"more\": put the hook and keyword there.", false),
        ChecklistItem("3-5 hashtags", "Mix niche and broad. Buffer data: hashtags linked to about 11% more reach.", false),
        ChecklistItem("Keyword on screen", "Add it to the opening text overlay (about 60 characters per screen).", false),
        ChecklistItem("Say the keyword", "TikTok processes spoken audio. Keep auto-captions on.", false),
        ChecklistItem("Hook in 1-3 seconds", "Finish rate and watch time are predicted signals.", true),
        ChecklistItem("Use a sound", "The soundtrack is a ranking input. Trending or original audio.", true),
        ChecklistItem("Give a reason to share or save", "Shares, saves and comments are predicted interactions.", true),
        ChecklistItem("Post 3-5 times a week", "Buffer's 11M-post data: more frequent posting gave more views per post.", false),
        ChecklistItem("No other app's watermark", "Content must pass moderation to reach For You.", true),
    )

    private val instagram = listOf(
        ChecklistItem("Max 5 hashtags", "Instagram limited captions to 5 hashtags from December 2025.", true),
        ChecklistItem("Caption up to 2,200 characters", "First ~125 characters show before \"more\": hook + keyword there.", false),
        ChecklistItem("Keywords in caption, name and bio", "Instagram search reads them. Public pro accounts can show on Google.", false),
        ChecklistItem("Reels up to 3 minutes", "3-minute Reels can be recommended to non-followers.", true),
        ChecklistItem("Hold attention", "Watch time is a top ranking signal.", true),
        ChecklistItem("Make it sendable", "Sends per reach is the top signal for reaching non-followers.", true),
        ChecklistItem("Original only", "Reposts and other apps' watermarks get less reach.", true),
        ChecklistItem("Try Trial Reels", "Test a Reel with non-followers before sharing to followers.", true),
        ChecklistItem("Alt text", "Describe the post with the keyword (about 100 characters).", false),
    )

    private val facebook = listOf(
        ChecklistItem("Original content", "Reposts, reactions without added value and light edits are deprioritized (March 2026).", true),
        ChecklistItem("Retention", "Early drop-off is a negative signal. Hook in the first 3 seconds.", true),
        ChecklistItem("Bring viewers back", "Returning viewers boost distribution. Post regular short videos.", true),
        ChecklistItem("Real conversation", "Ask a genuine question. Avoid \"like if...\" engagement bait.", true),
        ChecklistItem("All videos are Reels", "Since 2025 there is no length limit; under 90 seconds shows in more places.", false),
        ChecklistItem("Keyword-first caption", "Clear first line with the keyword, 1-3 relevant hashtags.", false),
        ChecklistItem("Captions on", "Many people watch without sound.", false),
    )
}
