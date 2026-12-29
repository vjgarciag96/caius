package com.vicgarci.caius.browser

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * One tab = one WebView plus the observable state the UI draws from it.
 *
 * The WebView reports what happens through two callback objects:
 * - [WebViewClient]: the page/network side (navigation, page start/finish, errors).
 * - [WebChromeClient]: the "browser chrome" side (progress, title, dialogs, fullscreen...).
 *
 * The callbacks write into Compose state, and the UI recomposes from it.
 * In milestone 2 a list of these becomes the tab model.
 */
class BrowserTab(context: Context) {

    var url by mutableStateOf("")
        private set
    var title by mutableStateOf("")
        private set
    var progress by mutableIntStateOf(100)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var canGoBack by mutableStateOf(false)
        private set
    var canGoForward by mutableStateOf(false)
        private set

    val isSecure: Boolean get() = url.startsWith("https://")

    @SuppressLint("SetJavaScriptEnabled")
    val webView: WebView = WebView(context).apply {
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true // localStorage; many sites break without it
            useWideViewPort = true // honour <meta name="viewport">
            loadWithOverviewMode = true // zoom out non-mobile pages to fit
            builtInZoomControls = true // pinch to zoom...
            displayZoomControls = false // ...without the old +/- buttons
            setSupportMultipleWindows(false) // popups open in this tab for now (milestone 4)
        }
        webViewClient = Client()
        webChromeClient = ChromeClient()
    }

    fun load(url: String) = webView.loadUrl(url)
    fun goBack() = webView.goBack()
    fun goForward() = webView.goForward()
    fun reload() = webView.reload()
    fun stop() = webView.stopLoading()

    /** Pauses JS timers, animations and media while the app is in the background. */
    fun pause() {
        webView.onPause()
        webView.pauseTimers() // note: global across all WebViews in the app
    }

    fun resume() {
        webView.resumeTimers()
        webView.onResume()
    }

    fun destroy() {
        webView.stopLoading()
        webView.destroy()
    }

    private fun syncNavigationState(view: WebView) {
        url = view.url.orEmpty()
        canGoBack = view.canGoBack()
        canGoForward = view.canGoForward()
    }

    private inner class Client : WebViewClient() {

        /**
         * Called when the page wants to navigate somewhere. Return false to let the
         * WebView load it, true if we handled it ourselves.
         */
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            return when (uri.scheme?.lowercase()) {
                "http", "https", "about", "data", "javascript", "file" -> false
                "intent" -> openIntentUri(view, uri)
                else -> openExternally(view.context, Intent(Intent.ACTION_VIEW, uri))
            }
        }

        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
            isLoading = true
            syncNavigationState(view)
        }

        override fun onPageFinished(view: WebView, url: String?) {
            isLoading = false
            syncNavigationState(view)
        }

        /** Fires on every history change, including JS pushState (single-page apps). */
        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            syncNavigationState(view)
        }

        /**
         * `intent://` links are how websites ask Android to open an app,
         * e.g. "open in the Maps app". Sanitized so a page can only reach
         * apps that declare themselves browsable.
         */
        private fun openIntentUri(view: WebView, uri: Uri): Boolean {
            val intent = try {
                Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
            } catch (e: Exception) {
                return true
            }
            intent.addCategory(Intent.CATEGORY_BROWSABLE)
            intent.component = null
            intent.selector = null

            if (!openExternally(view.context, intent)) {
                intent.getStringExtra("browser_fallback_url")?.let { view.loadUrl(it) }
            }
            return true
        }

        private fun openExternally(context: Context, intent: Intent): Boolean = try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }

    private inner class ChromeClient : WebChromeClient() {
        override fun onProgressChanged(view: WebView, newProgress: Int) {
            progress = newProgress
        }

        override fun onReceivedTitle(view: WebView, title: String?) {
            this@BrowserTab.title = title.orEmpty()
        }
    }
}
