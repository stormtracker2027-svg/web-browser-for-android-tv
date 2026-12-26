package com.example.data.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class SearchEngine(val label: String, val queryUrlPrefix: String) {
    GOOGLE("Google", "https://www.google.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BING("Bing", "https://www.bing.com/search?q="),
}

enum class CursorSize(val label: String, val scale: Float) {
    COMPACT("Compact", 0.85f),
    MEDIUM("Medium", 1.05f),
    LARGE("Large", 1.3f),
}

enum class CursorColorPreset(val label: String, val primary: Color, val glow: Color) {
    CYAN("Arctic Cyan", Color(0xFF38BDF8), Color(0xFF0EA5E9)),
    GOLD("Silk Amber", Color(0xFFFBBF24), Color(0xFFF59E0B)),
    WHITE("Pure White", Color(0xFFF8FAFC), Color(0xFF94A3B8)),
    INDIGO("Lumen Indigo", Color(0xFF818CF8), Color(0xFF6366F1)),
}

enum class CursorAutoHide(val label: String, val timeoutMs: Long) {
    THREE_SEC("3 sec", 3_000L),
    FIVE_SEC("5 sec", 5_000L),
    TEN_SEC("10 sec", 10_000L),
    NEVER("Always On", 0L),
}

data class BrowserSettings(
    val cursorSpeed: Float = 1.0f, // 0.5f .. 2.0f
    val cursorSize: CursorSize = CursorSize.MEDIUM,
    val cursorColor: CursorColorPreset = CursorColorPreset.CYAN,
    val cursorAutoHide: CursorAutoHide = CursorAutoHide.FIVE_SEC,
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val desktopModeDefault: Boolean = true,
    val javaScriptEnabled: Boolean = true,
    val tvSafeAreaEnabled: Boolean = false,
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New Tab",
    val url: String = "",
    val isHome: Boolean = true,
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = true,
    val isIncognito: Boolean = false,
    val isSecure: Boolean = false,
    val reloadTrigger: Int = 0,
    val backTrigger: Int = 0,
    val forwardTrigger: Int = 0,
    val stopTrigger: Int = 0,
    val loadUrlTrigger: Int = 0,
    val pendingUrl: String? = null,
)

data class DiscoverPick(
    val title: String,
    val subtitle: String,
    val url: String,
    val category: String,
    val accentHex: Long,
)

data class AiMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isPlaceholder: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
)

enum class AiQuickAction(val label: String, val promptTemplate: String) {
    SUMMARIZE("Summarize page", "Summarize this page in concise TV-friendly bullet points."),
    KEY_TAKEAWAYS("Key takeaways", "What are the 3 most important takeaways from this page?"),
    EXPLAIN_SIMPLY("Explain simply", "Explain the main topic of this page in plain language."),
    RELATED("Suggest next", "Suggest 3 related websites or topics worth exploring next."),
}

val CuratedDiscoverPicks: List<DiscoverPick> = listOf(
    DiscoverPick(
        title = "NASA+ Live & Science",
        subtitle = "Spaceflight news, missions & HD imagery",
        url = "https://www.nasa.gov",
        category = "Explore",
        accentHex = 0xFF38BDF8,
    ),
    DiscoverPick(
        title = "Reuters World",
        subtitle = "Global headlines in a clean reader layout",
        url = "https://www.reuters.com",
        category = "News",
        accentHex = 0xFFF59E0B,
    ),
    DiscoverPick(
        title = "Wikipedia Portal",
        subtitle = "Encyclopedia articles built for big screens",
        url = "https://www.wikipedia.org",
        category = "Knowledge",
        accentHex = 0xFF94A3B8,
    ),
    DiscoverPick(
        title = "Hacker News",
        subtitle = "Top engineering & technology discussions",
        url = "https://news.ycombinator.com",
        category = "Tech",
        accentHex = 0xFFF97316,
    ),
    DiscoverPick(
        title = "Weather Radar",
        subtitle = "Live local forecasts & storm outlook",
        url = "https://www.weather.gov",
        category = "Utility",
        accentHex = 0xFF34D399,
    ),
    DiscoverPick(
        title = "Internet Archive",
        subtitle = "Classic films, books & web history",
        url = "https://archive.org",
        category = "Culture",
        accentHex = 0xFF818CF8,
    ),
)
