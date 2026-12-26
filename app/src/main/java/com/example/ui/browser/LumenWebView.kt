package com.example.ui.browser

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.BrowserTab

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private const val TV_MOBILE_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 13; SmartTV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun LumenWebViewHost(
    tab: BrowserTab,
    javaScriptEnabled: Boolean,
    clearCacheToken: Int,
    onWebViewReady: (WebView?) -> Unit,
    onPageStarted: (url: String) -> Unit,
    onPageFinished: (url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onProgressChanged: (Float) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDirectTouch: () -> Unit,
    onUserMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var lastHandledLoadTrigger by remember { mutableIntStateOf(-1) }
    var lastHandledReloadTrigger by remember { mutableIntStateOf(tab.reloadTrigger) }
    var lastHandledBackTrigger by remember { mutableIntStateOf(tab.backTrigger) }
    var lastHandledForwardTrigger by remember { mutableIntStateOf(tab.forwardTrigger) }
    var lastHandledStopTrigger by remember { mutableIntStateOf(tab.stopTrigger) }
    var lastHandledDesktopMode by remember { mutableStateOf(tab.isDesktopMode) }
    var lastHandledJs by remember { mutableStateOf(javaScriptEnabled) }

    val webView = remember(tab.id) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(AndroidColor.parseColor("#080B12"))
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS

            settings.apply {
                this.javaScriptEnabled = javaScriptEnabled
                domStorageEnabled = !tab.isIncognito
                databaseEnabled = !tab.isIncognito
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = if (tab.isIncognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
                userAgentString = if (tab.isDesktopMode) DESKTOP_USER_AGENT else TV_MOBILE_USER_AGENT
                textZoom = 100
            }

            CookieManager.getInstance().setAcceptThirdPartyCookies(this, !tab.isIncognito)

            setOnTouchListener { _, event ->
                // Direct physical touch hides the virtual D-pad cursor smoothly.
                // Synthetic cursor clicks run with event.deviceId == -1 and event.eventTime - downTime == 45ms.
                if (event.action == MotionEvent.ACTION_DOWN && event.deviceId > 0) {
                    onDirectTouch()
                }
                false
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    url?.let(onPageStarted)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val safeUrl = url.orEmpty()
                    val safeTitle = view?.title.orEmpty().ifBlank { safeUrl }
                    onPageFinished(
                        safeUrl,
                        safeTitle,
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false,
                    )
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase().orEmpty()
                    return if (scheme == "http" || scheme == "https" || scheme == "about") {
                        false
                    } else {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        } catch (_: Exception) {
                            onUserMessage("No app available to open $scheme links")
                        }
                        true
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    onProgressChanged((newProgress / 100f).coerceIn(0f, 1f))
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    super.onReceivedTitle(view, title)
                    if (!title.isNullOrBlank()) {
                        onTitleChanged(title)
                    }
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    super.onShowCustomView(view, callback)
                    customVideoView = view
                    customViewCallback = callback
                }

                override fun onHideCustomView() {
                    super.onHideCustomView()
                    customVideoView = null
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                }
            }

            setDownloadListener { url, _, _, _, _ ->
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                } catch (_: Exception) {
                    onUserMessage("Download link opened externally isn't supported here")
                }
            }
        }
    }

    DisposableEffect(webView) {
        onWebViewReady(webView)
        onDispose {
            onWebViewReady(null)
            webView.stopLoading()
            webView.destroy()
        }
    }

    LaunchedEffect(clearCacheToken) {
        if (clearCacheToken > 0) {
            webView.clearCache(true)
            webView.clearFormData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
    }

    LaunchedEffect(tab.loadUrlTrigger, tab.pendingUrl) {
        val target = tab.pendingUrl
        if (!target.isNullOrBlank() && tab.loadUrlTrigger != lastHandledLoadTrigger) {
            lastHandledLoadTrigger = tab.loadUrlTrigger
            webView.loadUrl(target)
        }
    }

    LaunchedEffect(tab.reloadTrigger) {
        if (tab.reloadTrigger != lastHandledReloadTrigger) {
            lastHandledReloadTrigger = tab.reloadTrigger
            webView.reload()
        }
    }

    LaunchedEffect(tab.backTrigger) {
        if (tab.backTrigger != lastHandledBackTrigger) {
            lastHandledBackTrigger = tab.backTrigger
            if (webView.canGoBack()) {
                webView.goBack()
            }
        }
    }

    LaunchedEffect(tab.forwardTrigger) {
        if (tab.forwardTrigger != lastHandledForwardTrigger) {
            lastHandledForwardTrigger = tab.forwardTrigger
            if (webView.canGoForward()) {
                webView.goForward()
            }
        }
    }

    LaunchedEffect(tab.stopTrigger) {
        if (tab.stopTrigger != lastHandledStopTrigger) {
            lastHandledStopTrigger = tab.stopTrigger
            webView.stopLoading()
        }
    }

    LaunchedEffect(tab.isDesktopMode) {
        if (tab.isDesktopMode != lastHandledDesktopMode) {
            lastHandledDesktopMode = tab.isDesktopMode
            webView.settings.userAgentString = if (tab.isDesktopMode) DESKTOP_USER_AGENT else TV_MOBILE_USER_AGENT
            if (!tab.isHome && tab.url.isNotBlank()) {
                webView.reload()
            }
        }
    }

    LaunchedEffect(javaScriptEnabled) {
        if (javaScriptEnabled != lastHandledJs) {
            lastHandledJs = javaScriptEnabled
            webView.settings.javaScriptEnabled = javaScriptEnabled
            if (!tab.isHome && tab.url.isNotBlank()) {
                webView.reload()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize(),
        )

        customVideoView?.let { videoView ->
            AndroidView(
                factory = { videoView },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
            )
        }
    }
}
