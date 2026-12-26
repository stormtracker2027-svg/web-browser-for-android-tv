package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarkEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.LumenDatabase
import com.example.data.model.AiMessage
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserTab
import com.example.data.model.CursorAutoHide
import com.example.data.model.CursorColorPreset
import com.example.data.model.CursorSize
import com.example.data.model.SearchEngine
import com.example.data.repository.AiRepository
import com.example.data.repository.BrowserRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LumenUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab(isHome = true, title = "Start Page")),
    val activeTabId: String = tabs.first().id,
    val isChromeVisible: Boolean = true,
    val showAiPanel: Boolean = false,
    val showTabsSheet: Boolean = false,
    val showLibrarySheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showAddBookmarkDialog: Boolean = false,
    val showRemotePad: Boolean = false,
    val clearCacheToken: Int = 0,
    val aiMessages: List<AiMessage> = emptyList(),
    val isAiThinking: Boolean = false,
    val aiLiveConnected: Boolean = false,
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val database = LumenDatabase.getInstance(application)
    private val browserRepository = BrowserRepository(database.bookmarkDao(), database.historyDao())
    private val settingsRepository = SettingsRepository(application)
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    private val _uiState = MutableStateFlow(
        LumenUiState(aiLiveConnected = aiRepository.isLiveAiConnected),
    )
    val uiState: StateFlow<LumenUiState> = _uiState.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = browserRepository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = browserRepository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<BrowserSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowserSettings())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    // Navigation & Tabs
    fun navigateToInput(rawInput: String) {
        val currentSettings = settings.value
        val targetUrl = BrowserRepository.normalizeUrl(rawInput, currentSettings.searchEngine)
        if (targetUrl.isBlank()) return
        navigateToUrl(targetUrl)
    }

    fun navigateToUrl(url: String, titleHint: String? = null) {
        if (url.isBlank()) return
        val secure = url.startsWith("https://", ignoreCase = true)
        updateActiveTab { tab ->
            tab.copy(
                isHome = false,
                url = url,
                pendingUrl = url,
                loadUrlTrigger = tab.loadUrlTrigger + 1,
                title = titleHint ?: BrowserRepository.extractDomain(url),
                isLoading = true,
                progress = 0.08f,
                isSecure = secure,
            )
        }
        _uiState.update { it.copy(showTabsSheet = false, showLibrarySheet = false, isChromeVisible = true) }
    }

    fun goHome() {
        updateActiveTab { tab ->
            tab.copy(
                isHome = true,
                isLoading = false,
                progress = 0f,
                title = if (tab.isIncognito) "Private Start" else "Start Page",
                url = "",
            )
        }
        _uiState.update { it.copy(isChromeVisible = true) }
    }

    fun goBack() {
        updateActiveTab { it.copy(backTrigger = it.backTrigger + 1) }
    }

    fun goForward() {
        updateActiveTab { it.copy(forwardTrigger = it.forwardTrigger + 1) }
    }

    fun reload() {
        updateActiveTab { it.copy(reloadTrigger = it.reloadTrigger + 1, isLoading = true) }
    }

    fun stopLoading() {
        updateActiveTab { it.copy(stopTrigger = it.stopTrigger + 1, isLoading = false) }
    }

    fun toggleDesktopModeForActiveTab() {
        updateActiveTab { it.copy(isDesktopMode = !it.isDesktopMode) }
        val modeName = if (uiState.value.activeTab.isDesktopMode) "Desktop site" else "TV / Mobile site"
        emitMessage("Switched to $modeName")
    }

    fun onPageStarted(tabId: String, url: String) {
        updateTabById(tabId) { tab ->
            if (tab.isHome) tab else tab.copy(
                url = url,
                isLoading = true,
                isSecure = url.startsWith("https://", ignoreCase = true),
            )
        }
    }

    fun onPageFinished(
        tabId: String,
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
    ) {
        var recordToHistory = false
        updateTabById(tabId) { tab ->
            if (tab.isHome) tab else {
                recordToHistory = !tab.isIncognito
                tab.copy(
                    url = url,
                    title = title.ifBlank { BrowserRepository.extractDomain(url) },
                    isLoading = false,
                    progress = 1f,
                    canGoBack = canGoBack,
                    canGoForward = canGoForward,
                    isSecure = url.startsWith("https://", ignoreCase = true),
                )
            }
        }
        if (recordToHistory && url.startsWith("http")) {
            viewModelScope.launch {
                browserRepository.recordHistory(title, url)
            }
        }
    }

    fun onProgressChanged(tabId: String, progress: Float) {
        updateTabById(tabId) { it.copy(progress = progress, isLoading = progress < 0.99f) }
    }

    fun onTitleChanged(tabId: String, title: String) {
        updateTabById(tabId) { if (it.isHome) it else it.copy(title = title) }
    }

    fun openNewTab(incognito: Boolean = false) {
        val newTab = BrowserTab(
            isHome = true,
            title = if (incognito) "Private Start" else "Start Page",
            isDesktopMode = settings.value.desktopModeDefault,
            isIncognito = incognito,
        )
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + newTab,
                activeTabId = newTab.id,
                showTabsSheet = false,
                isChromeVisible = true,
            )
        }
        emitMessage(if (incognito) "Opened private tab" else "Opened new tab")
    }

    fun selectTab(tabId: String) {
        _uiState.update { it.copy(activeTabId = tabId, showTabsSheet = false, isChromeVisible = true) }
    }

    fun closeTab(tabId: String) {
        _uiState.update { state ->
            val remaining = state.tabs.filterNot { it.id == tabId }
            if (remaining.isEmpty()) {
                val fresh = BrowserTab(isDesktopMode = settings.value.desktopModeDefault)
                state.copy(tabs = listOf(fresh), activeTabId = fresh.id)
            } else {
                val nextActive = if (state.activeTabId == tabId) remaining.last().id else state.activeTabId
                state.copy(tabs = remaining, activeTabId = nextActive)
            }
        }
    }

    // Bookmarks & History
    fun toggleBookmarkForCurrentPage() {
        val tab = uiState.value.activeTab
        if (tab.isHome || tab.url.isBlank()) return
        val currentlySaved = bookmarks.value.any { it.url == tab.url }
        viewModelScope.launch {
            browserRepository.toggleBookmark(tab.title, tab.url, currentlySaved)
            emitMessage(if (currentlySaved) "Removed bookmark" else "Pinned to Quick Access")
        }
    }

    fun addCustomBookmark(title: String, rawUrl: String) {
        viewModelScope.launch {
            browserRepository.addBookmark(title, rawUrl)
            _uiState.update { it.copy(showAddBookmarkDialog = false) }
            emitMessage("Bookmark saved")
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { browserRepository.deleteBookmark(id) }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { browserRepository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            browserRepository.clearHistory()
            emitMessage("Browsing history cleared")
        }
    }

    fun clearWebCache() {
        _uiState.update { it.copy(clearCacheToken = it.clearCacheToken + 1) }
        emitMessage("Web cache & cookies cleared")
    }

    // Settings
    fun setCursorSpeed(speed: Float) = viewModelScope.launch { settingsRepository.setCursorSpeed(speed) }
    fun setCursorSize(size: CursorSize) = viewModelScope.launch { settingsRepository.setCursorSize(size) }
    fun setCursorColor(color: CursorColorPreset) = viewModelScope.launch { settingsRepository.setCursorColor(color) }
    fun setCursorAutoHide(autoHide: CursorAutoHide) = viewModelScope.launch { settingsRepository.setCursorAutoHide(autoHide) }
    fun setSearchEngine(engine: SearchEngine) = viewModelScope.launch { settingsRepository.setSearchEngine(engine) }
    fun setDesktopModeDefault(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDesktopModeDefault(enabled) }
    fun setJavaScriptEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setJavaScriptEnabled(enabled) }
    fun setTvSafeAreaEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setTvSafeAreaEnabled(enabled) }

    // Panels & Chrome
    fun toggleChromeVisibility() = _uiState.update { it.copy(isChromeVisible = !it.isChromeVisible) }
    fun setChromeVisible(visible: Boolean) = _uiState.update { it.copy(isChromeVisible = visible) }
    fun setShowAiPanel(show: Boolean) = _uiState.update { it.copy(showAiPanel = show) }
    fun setShowTabsSheet(show: Boolean) = _uiState.update { it.copy(showTabsSheet = show) }
    fun setShowLibrarySheet(show: Boolean) = _uiState.update { it.copy(showLibrarySheet = show) }
    fun setShowSettingsSheet(show: Boolean) = _uiState.update { it.copy(showSettingsSheet = show) }
    fun setShowAddBookmarkDialog(show: Boolean) = _uiState.update { it.copy(showAddBookmarkDialog = show) }
    fun setShowRemotePad(show: Boolean) = _uiState.update { it.copy(showRemotePad = show) }

    fun dismissOverlays(): Boolean {
        val state = _uiState.value
        return when {
            state.showAddBookmarkDialog -> {
                _uiState.update { it.copy(showAddBookmarkDialog = false) }
                true
            }
            state.showSettingsSheet -> {
                _uiState.update { it.copy(showSettingsSheet = false) }
                true
            }
            state.showLibrarySheet -> {
                _uiState.update { it.copy(showLibrarySheet = false) }
                true
            }
            state.showTabsSheet -> {
                _uiState.update { it.copy(showTabsSheet = false) }
                true
            }
            state.showAiPanel -> {
                _uiState.update { it.copy(showAiPanel = false) }
                true
            }
            else -> false
        }
    }

    // AI Assistant (routed through single AiRepository boundary)
    fun askAi(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _uiState.value.isAiThinking) return
        val tab = _uiState.value.activeTab

        _uiState.update { state ->
            state.copy(
                showAiPanel = true,
                isAiThinking = true,
                aiMessages = state.aiMessages + AiMessage(isUser = true, text = trimmed),
            )
        }

        viewModelScope.launch {
            val reply = aiRepository.ask(
                prompt = trimmed,
                pageTitle = tab.title,
                pageUrl = if (tab.isHome) "" else tab.url,
            )
            _uiState.update { state ->
                state.copy(
                    isAiThinking = false,
                    aiMessages = state.aiMessages + AiMessage(
                        isUser = false,
                        text = reply,
                        isPlaceholder = !aiRepository.isLiveAiConnected,
                    ),
                )
            }
        }
    }

    fun clearAiConversation() {
        _uiState.update { it.copy(aiMessages = emptyList()) }
    }

    private fun updateActiveTab(transform: (BrowserTab) -> BrowserTab) {
        updateTabById(_uiState.value.activeTabId, transform)
    }

    private fun updateTabById(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) transform(tab) else tab
                },
            )
        }
    }
}
