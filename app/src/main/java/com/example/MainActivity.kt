package com.example

import android.os.Bundle
import android.view.KeyEvent
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.BrowserViewModel
import com.example.ui.browser.CursorController
import com.example.ui.browser.LumenWebViewHost
import com.example.ui.browser.VirtualCursorOverlay
import com.example.ui.components.AddBookmarkDialog
import com.example.ui.components.AiSidePanel
import com.example.ui.components.BrowserChromeBar
import com.example.ui.components.LibraryDialog
import com.example.ui.components.OnScreenRemotePad
import com.example.ui.components.SettingsDialog
import com.example.ui.components.TabsSwitcherDialog
import com.example.ui.screens.SilkHomeScreen
import com.example.ui.theme.ArcticCyan
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LumenTvTheme
import com.example.ui.theme.ObsidianBase

class MainActivity : ComponentActivity() {
    private val viewModel: BrowserViewModel by viewModels()
    private val cursorController = CursorController()
    private var activeWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            LumenTvTheme {
                LumenBrowserApp(
                    viewModel = viewModel,
                    cursorController = cursorController,
                    onActiveWebViewChanged = { activeWebView = it },
                )
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val state = viewModel.uiState.value
        val hasBlockingOverlay = state.showAiPanel ||
            state.showTabsSheet ||
            state.showLibrarySheet ||
            state.showSettingsSheet ||
            state.showAddBookmarkDialog

        // Let standard focus navigation work inside overlays and dialogs
        if (hasBlockingOverlay) {
            return super.dispatchKeyEvent(event)
        }

        // Toggle floating Silk toolbar via remote Menu button
        if (event.keyCode == KeyEvent.KEYCODE_MENU && event.action == KeyEvent.ACTION_UP) {
            viewModel.toggleChromeVisibility()
            return true
        }

        // Smooth virtual cursor activates immediately on D-pad input when browsing web pages
        val shouldDriveCursor = !state.activeTab.isHome && activeWebView != null
        if (shouldDriveCursor) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    cursorController.setDirection(up = event.action == KeyEvent.ACTION_DOWN)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    cursorController.setDirection(down = event.action == KeyEvent.ACTION_DOWN)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    cursorController.setDirection(left = event.action == KeyEvent.ACTION_DOWN)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    cursorController.setDirection(right = event.action == KeyEvent.ACTION_DOWN)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER, -> {
                    if (cursorController.isVisible && event.action == KeyEvent.ACTION_UP) {
                        cursorController.performClick(activeWebView)
                        return true
                    }
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }
}

@Composable
private fun LumenBrowserApp(
    viewModel: BrowserViewModel,
    cursorController: CursorController,
    onActiveWebViewChanged: (WebView?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var currentWebView by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(currentWebView) {
        onActiveWebViewChanged(currentWebView)
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val activeTab = uiState.activeTab
    val isCurrentBookmarked = remember(bookmarks, activeTab.url) {
        activeTab.url.isNotBlank() && bookmarks.any { it.url == activeTab.url }
    }

    // Properly unwind overlays -> WebView history -> Home
    BackHandler(
        enabled = uiState.showAiPanel ||
            uiState.showTabsSheet ||
            uiState.showLibrarySheet ||
            uiState.showSettingsSheet ||
            uiState.showAddBookmarkDialog ||
            !activeTab.isHome,
    ) {
        if (!viewModel.dismissOverlays()) {
            if (!activeTab.isHome) {
                if (activeTab.canGoBack) {
                    viewModel.goBack()
                } else {
                    viewModel.goHome()
                }
            }
        }
    }

    val overscanPadding = if (settings.tvSafeAreaEnabled) 18.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(overscanPadding),
    ) {
        // Primary Viewport: either Silk Start Page or active hardware-accelerated WebView
        if (activeTab.isHome) {
            SilkHomeScreen(
                bookmarks = bookmarks,
                history = history,
                searchEngine = settings.searchEngine,
                isIncognito = activeTab.isIncognito,
                tabCount = uiState.tabs.size,
                onNavigate = { input -> viewModel.navigateToInput(input) },
                onOpenUrl = { url, title -> viewModel.navigateToUrl(url, title) },
                onAddBookmarkClick = { viewModel.setShowAddBookmarkDialog(true) },
                onOpenAiPanel = { viewModel.setShowAiPanel(true) },
                onOpenTabs = { viewModel.setShowTabsSheet(true) },
                onOpenLibrary = { viewModel.setShowLibrarySheet(true) },
                onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                onToggleRemotePad = { viewModel.setShowRemotePad(!uiState.showRemotePad) },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LumenWebViewHost(
                tab = activeTab,
                javaScriptEnabled = settings.javaScriptEnabled,
                clearCacheToken = uiState.clearCacheToken,
                onWebViewReady = { webView -> currentWebView = webView },
                onPageStarted = { url -> viewModel.onPageStarted(activeTab.id, url) },
                onPageFinished = { url, title, canBack, canFwd ->
                    viewModel.onPageFinished(activeTab.id, url, title, canBack, canFwd)
                },
                onProgressChanged = { progress -> viewModel.onProgressChanged(activeTab.id, progress) },
                onTitleChanged = { title -> viewModel.onTitleChanged(activeTab.id, title) },
                onDirectTouch = { cursorController.hide() },
                onUserMessage = { viewModel.emitMessage(it) },
                modifier = Modifier.fillMaxSize(),
            )

            // Floating Silk Browser Toolbar
            BrowserChromeBar(
                visible = uiState.isChromeVisible,
                tab = activeTab,
                tabCount = uiState.tabs.size,
                isBookmarked = isCurrentBookmarked,
                isRemotePadVisible = uiState.showRemotePad,
                isCursorVisible = cursorController.isVisible,
                onHome = { viewModel.goHome() },
                onBack = { viewModel.goBack() },
                onForward = { viewModel.goForward() },
                onReloadOrStop = {
                    if (activeTab.isLoading) viewModel.stopLoading() else viewModel.reload()
                },
                onNavigateInput = { input -> viewModel.navigateToInput(input) },
                onToggleBookmark = { viewModel.toggleBookmarkForCurrentPage() },
                onToggleDesktopMode = { viewModel.toggleDesktopModeForActiveTab() },
                onToggleRemotePad = { viewModel.setShowRemotePad(!uiState.showRemotePad) },
                onOpenTabs = { viewModel.setShowTabsSheet(true) },
                onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                onOpenAi = { viewModel.setShowAiPanel(true) },
                onHideBar = { viewModel.setChromeVisible(false) },
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // Minimal restore pill when toolbar is collapsed
            AnimatedVisibility(
                visible = !uiState.isChromeVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
            ) {
                Surface(
                    onClick = { viewModel.setChromeVisible(true) },
                    shape = RoundedCornerShape(20.dp),
                    color = GlassSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 8.dp,
                    modifier = Modifier.testTag("restore_chrome_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Show toolbar",
                            tint = ArcticCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Menu",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Subtle live badge when D-pad cursor is awake
        AnimatedVisibility(
            visible = cursorController.isVisible && !uiState.showAiPanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GlassSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, settings.cursorColor.primary.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mouse,
                        contentDescription = null,
                        tint = settings.cursorColor.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Cursor Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }

        // Optional On-Screen TV Remote Pad (handy for testing smooth cursor physics in emulator/touch!)
        AnimatedVisibility(
            visible = uiState.showRemotePad,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
        ) {
            OnScreenRemotePad(
                onDirectionChanged = { up, down, left, right ->
                    cursorController.setDirection(up = up, down = down, left = left, right = right)
                },
                onCenterClick = {
                    if (!activeTab.isHome && currentWebView != null) {
                        cursorController.performClick(currentWebView)
                    } else {
                        cursorController.wakeFromDpad()
                        viewModel.emitMessage("Open a website to click links with the cursor")
                    }
                },
                onBack = {
                    if (!activeTab.isHome && activeTab.canGoBack) {
                        viewModel.goBack()
                    } else {
                        viewModel.goHome()
                    }
                },
                onHome = { viewModel.goHome() },
                onDismiss = { viewModel.setShowRemotePad(false) },
            )
        }

        // Silky-smooth virtual cursor overlay — stays hidden until D-pad / Remote input!
        VirtualCursorOverlay(
            controller = cursorController,
            speedMultiplier = settings.cursorSpeed,
            cursorSize = settings.cursorSize,
            colorPreset = settings.cursorColor,
            autoHideTimeoutMs = settings.cursorAutoHide.timeoutMs,
            targetWebView = currentWebView,
            onEdgeScrollY = { deltaY ->
                if (!activeTab.isHome && deltaY != 0) {
                    currentWebView?.scrollBy(0, deltaY)
                }
            },
        )

        // Slide-in Lumen AI Panel
        AiSidePanel(
            visible = uiState.showAiPanel,
            messages = uiState.aiMessages,
            isThinking = uiState.isAiThinking,
            isLiveAiConnected = uiState.aiLiveConnected,
            pageTitle = activeTab.title,
            pageUrl = if (activeTab.isHome) "" else activeTab.url,
            onAsk = { viewModel.askAi(it) },
            onClear = { viewModel.clearAiConversation() },
            onDismiss = { viewModel.setShowAiPanel(false) },
            modifier = Modifier.align(Alignment.CenterEnd),
        )

        // Modals & Dialogs
        if (uiState.showTabsSheet) {
            TabsSwitcherDialog(
                tabs = uiState.tabs,
                activeTabId = uiState.activeTabId,
                onSelectTab = { viewModel.selectTab(it) },
                onCloseTab = { viewModel.closeTab(it) },
                onNewTab = { incognito -> viewModel.openNewTab(incognito) },
                onDismiss = { viewModel.setShowTabsSheet(false) },
            )
        }

        if (uiState.showLibrarySheet) {
            LibraryDialog(
                bookmarks = bookmarks,
                history = history,
                onOpenUrl = { url, title -> viewModel.navigateToUrl(url, title) },
                onAddBookmarkClick = {
                    viewModel.setShowLibrarySheet(false)
                    viewModel.setShowAddBookmarkDialog(true)
                },
                onDeleteBookmark = { viewModel.deleteBookmark(it) },
                onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                onClearHistory = { viewModel.clearHistory() },
                onDismiss = { viewModel.setShowLibrarySheet(false) },
            )
        }

        if (uiState.showSettingsSheet) {
            SettingsDialog(
                settings = settings,
                onCursorSpeedChange = { viewModel.setCursorSpeed(it) },
                onCursorSizeChange = { viewModel.setCursorSize(it) },
                onCursorColorChange = { viewModel.setCursorColor(it) },
                onCursorAutoHideChange = { viewModel.setCursorAutoHide(it) },
                onSearchEngineChange = { viewModel.setSearchEngine(it) },
                onDesktopDefaultChange = { viewModel.setDesktopModeDefault(it) },
                onJavaScriptChange = { viewModel.setJavaScriptEnabled(it) },
                onTvSafeAreaChange = { viewModel.setTvSafeAreaEnabled(it) },
                onClearHistory = { viewModel.clearHistory() },
                onClearCache = { viewModel.clearWebCache() },
                onDismiss = { viewModel.setShowSettingsSheet(false) },
            )
        }

        if (uiState.showAddBookmarkDialog) {
            AddBookmarkDialog(
                initialTitle = if (activeTab.isHome) "" else activeTab.title,
                initialUrl = if (activeTab.isHome) "" else activeTab.url,
                onSave = { title, url -> viewModel.addCustomBookmark(title, url) },
                onDismiss = { viewModel.setShowAddBookmarkDialog(false) },
            )
        }

        // Snackbar messages above bottom safe area
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 16.dp),
        )
    }
}
