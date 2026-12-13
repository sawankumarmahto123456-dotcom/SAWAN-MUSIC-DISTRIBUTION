package com.example.data.repository

import kotlinx.coroutines.delay

enum class AiToolMode(val title: String, val promptHint: String) {
    CHAT("Artist Chat", "Ask SAWAN AI anything about your release strategy..."),
    METADATA("Metadata & Genre", "Describe your song mood, tempo, and instruments..."),
    DESCRIPTION("Release Bio", "Enter song title, story, and vibe..."),
    CAPTIONS("Promo Captions", "Enter track name & target platform (Reels/Shorts/TikTok)..."),
    CHECKLIST("Release Checklist", "Enter target release date & release type..."),
    INSIGHTS("Career Insights", "Ask for a breakdown of your catalog & growth...")
}

data class AiReply(
    val content: String,
    val isPlaceholder: Boolean = true
)

/**
 * Unified AI interface so Firebase AI Logic (Gemini) can be wired cleanly whenever Firebase is enabled.
 */
interface AiRepository {
    suspend fun generateResponse(
        mode: AiToolMode,
        userPrompt: String,
        artistName: String,
        releaseCount: Int,
        totalStreams: Long
    ): AiReply
}

/**
 * Local placeholder implementation used when Firebase AI Logic is disabled.
 * Clearly labels every output as a sample preview requiring Firebase AI Logic for live Gemini inference.
 */
class PlaceholderAiRepository : AiRepository {
    override suspend fun generateResponse(
        mode: AiToolMode,
        userPrompt: String,
        artistName: String,
        releaseCount: Int,
        totalStreams: Long
    ): AiReply {
        delay(450L)
        val topic = userPrompt.trim().ifBlank { "your upcoming release" }
        val text = when (mode) {
            AiToolMode.CHAT -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Hey $artistName! Based on your prompt ("$topic") and your current catalog ($releaseCount releases, $totalStreams recorded streams):
                • Lock in a 21-day pre-save runway before your release date.
                • Prepare a 15-second lossless hook cut for Reels & YouTube Shorts.
                • Pitch editorial moods clearly using 2 primary genres + 3 tempo descriptors.
            """.trimIndent()

            AiToolMode.METADATA -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Suggested Metadata for "$topic":
                • Primary Genre: Electronic / Indie Pop
                • Subgenre: Synthwave / Atmospheric Chill
                • Mood Tags: Late-Night, Cinematic, Neon, Reflective
                • Recommended Language: English / Bilingual Hook
                • Copyright Format: © 2026 $artistName | ℗ 2026 $artistName Studio
            """.trimIndent()

            AiToolMode.DESCRIPTION -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Press & DSP Bio Draft for "$topic":
                "$artistName returns with '$topic', an immersive sonic statement blending crisp analog textures with modern 2026 production. Built for late-night headphones and festival sound systems alike, the release captures raw emotion and futuristic polish."
            """.trimIndent()

            AiToolMode.CAPTIONS -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Social Media Caption Pack for "$topic":
                1. "Turn the lights low. '$topic' is officially out everywhere. Link in bio."
                2. "From late-night studio stems to your headphones — stream '$topic' by $artistName now."
                3. "POV: You found your 2 AM drive anthem. #SawanMusic #NewMusic2026"
            """.trimIndent()

            AiToolMode.CHECKLIST -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Smart Release Checklist for "$topic":
                [✓] Export 24-bit/48kHz WAV or FLAC master (-14 LUFS integrated)
                [✓] Verify 3000×3000px square cover art without store logos or URLs
                [ ] Double-check songwriter, composer & producer credits
                [ ] Schedule release at least 14 days ahead for playlist pitching
                [ ] Prepare Creator Profile Card & Countdown teaser
            """.trimIndent()

            AiToolMode.INSIGHTS -> """
                [Sample AI Preview — Enable Firebase AI Logic for live Gemini responses]

                Career Insights Snapshot for $artistName:
                • Catalog Footprint: $releaseCount release(s) | $totalStreams streams tracked.
                • Next Milestone: Pair consistent 4–6 week single drops to grow your Artist Streak and unlock Global Footprint badges.
                • Note: Connect Firebase AI Logic in AI Studio to unlock live Gemini analysis of your catalog.
            """.trimIndent()
        }
        return AiReply(content = text, isPlaceholder = true)
    }
}
