package com.example.data.repository

import android.net.Uri
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.HistoryDao
import com.example.data.local.HistoryEntity
import com.example.data.model.SearchEngine
import kotlinx.coroutines.flow.Flow

class BrowserRepository(
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao,
) {
    val bookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeAll()
    val history: Flow<List<HistoryEntity>> = historyDao.observeRecent()

    fun observeIsBookmarked(url: String): Flow<Boolean> = bookmarkDao.observeIsBookmarked(url)

    suspend fun addBookmark(title: String, rawUrl: String, category: String = "Pinned", accentHex: Long = 0xFF38BDF8) {
        val normalized = normalizeUrl(rawUrl, SearchEngine.GOOGLE)
        if (normalized.isBlank()) return
        val cleanTitle = title.trim().ifBlank { extractDomain(normalized) }
        bookmarkDao.upsert(
            BookmarkEntity(
                title = cleanTitle,
                url = normalized,
                category = category,
                accentHex = accentHex,
                sortOrder = 0,
            ),
        )
    }

    suspend fun toggleBookmark(title: String, url: String, currentlyBookmarked: Boolean) {
        if (url.isBlank()) return
        if (currentlyBookmarked) {
            bookmarkDao.deleteByUrl(url)
        } else {
            addBookmark(title = title.ifBlank { extractDomain(url) }, rawUrl = url)
        }
    }

    suspend fun deleteBookmark(id: Long) = bookmarkDao.deleteById(id)

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url == "about:blank") return
        historyDao.insert(
            HistoryEntity(
                title = title.trim().ifBlank { extractDomain(url) },
                url = url,
                visitedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteHistoryItem(id: Long) = historyDao.deleteById(id)

    suspend fun clearHistory() = historyDao.clearAll()

    companion object {
        private val UrlSchemeRegex = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")
        private val DomainLikeRegex = Regex("^([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*|\\?.*|#.*)?$")

        fun normalizeUrl(input: String, searchEngine: SearchEngine): String {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return ""
            return when {
                UrlSchemeRegex.matches(trimmed) -> trimmed
                trimmed.startsWith("localhost", ignoreCase = true) -> "http://$trimmed"
                !trimmed.contains(" ") && DomainLikeRegex.matches(trimmed) -> "https://$trimmed"
                else -> searchEngine.queryUrlPrefix + Uri.encode(trimmed)
            }
        }

        fun extractDomain(url: String): String {
            return try {
                val host = Uri.parse(url).host.orEmpty().removePrefix("www.")
                host.ifBlank { url }
            } catch (_: Exception) {
                url
            }
        }
    }
}
