package com.example.data.repository

import kotlinx.coroutines.delay

/**
 * Single AI boundary for Lumen TV.
 * Live Gemini integration requires Firebase AI Logic (declined during setup),
 * so the active implementation returns clearly labeled sample responses.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean

    suspend fun ask(
        prompt: String,
        pageTitle: String,
        pageUrl: String,
    ): String
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun ask(
        prompt: String,
        pageTitle: String,
        pageUrl: String,
    ): String {
        delay(350)
        val contextLine = if (pageUrl.isNotBlank()) {
            val label = pageTitle.ifBlank { BrowserRepository.extractDomain(pageUrl) }
            "Viewing: $label ($pageUrl)"
        } else {
            "Viewing: Lumen TV Start Page"
        }

        val normalized = prompt.lowercase()
        val body = when {
            "summarize" in normalized ->
                "• Sample headline: Quick overview tailored for a 10-foot TV screen.\n" +
                    "• Sample detail: Highlights main sections, media links, and top navigation.\n" +
                    "• Sample tip: Use D-pad cursor mode to glide over dense menus smoothly."

            "takeaway" in normalized ->
                "1. Sample takeaway: Primary topic summary would appear here.\n" +
                    "2. Sample takeaway: Supporting facts and stats extracted from the active page.\n" +
                    "3. Sample takeaway: Suggested follow-up reading tailored to your TV session."

            "explain" in normalized ->
                "Sample plain-language explanation: When Firebase AI Logic is enabled, Lumen AI " +
                    "breaks down complex articles, guides, and technical terms on \"$pageTitle\" " +
                    "into clear living-room-friendly language."

            "related" in normalized || "suggest" in normalized ->
                "• Sample pick 1: Wikipedia deep-dive on this subject\n" +
                    "• Sample pick 2: Latest news coverage & video explainers\n" +
                    "• Sample pick 3: Beginner-friendly overview guide"

            else ->
                "Sample response to \"$prompt\": Connect Firebase AI Logic to unlock live Gemini " +
                    "answers, real-time page summaries, and smart TV search recommendations."
        }

        return "[Sample Response — Firebase Not Enabled]\n$contextLine\n\n$body"
    }
}
