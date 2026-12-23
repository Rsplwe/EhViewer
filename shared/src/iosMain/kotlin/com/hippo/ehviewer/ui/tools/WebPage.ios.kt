package com.hippo.ehviewer.ui.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import com.hippo.ehviewer.ktor.MOBILE_USER_AGENT
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSError
import platform.Foundation.NSHTTPCookie
import platform.Foundation.NSHTTPCookieStorage
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.WebKit.WKWebsiteDataStore
import platform.darwin.NSObject

private class IosWebPageState(val url: String) : WebPageState {
    override var isLoading by mutableStateOf(true)

    // Never keep cookies outside of the shared storage
    val webView: WKWebView by lazy {
        val configuration = WKWebViewConfiguration().apply { websiteDataStore = WKWebsiteDataStore.nonPersistentDataStore() }
        WKWebView(CGRectZero.readValue(), configuration).apply {
            // Always use mobile user-agent to bypass Cloudflare
            customUserAgent = MOBILE_USER_AGENT
            allowsBackForwardNavigationGestures = true
            navigationDelegate = delegate
        }
    }

    private val cookieStore get() = webView.configuration.websiteDataStore.httpCookieStore
    private val sharedStorage = NSHTTPCookieStorage.sharedHTTPCookieStorage

    private val delegate: WKNavigationDelegateProtocol = object : NSObject(), WKNavigationDelegateProtocol {
        @ObjCSignatureOverride
        override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
            isLoading = true
        }

        @ObjCSignatureOverride
        override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) = exportCookies { isLoading = false }

        @ObjCSignatureOverride
        override fun webView(webView: WKWebView, didFailNavigation: WKNavigation?, withError: NSError) {
            isLoading = false
        }
    }

    fun load() {
        val cookies = sharedStorage.cookies.orEmpty()
        var remaining = cookies.size
        fun loadIfReady() {
            if (remaining == 0) webView.loadRequest(NSURLRequest(uRL = NSURL(string = url)))
        }
        cookies.forEach {
            cookieStore.setCookie(it as NSHTTPCookie) {
                remaining--
                loadIfReady()
            }
        }
        loadIfReady()
    }

    fun exportCookies(onFinish: () -> Unit = {}) = cookieStore.getAllCookies { cookies: List<*>? ->
        cookies?.forEach { sharedStorage.setCookie(it as NSHTTPCookie) }
        onFinish()
    }

    override fun evaluateJavaScript(script: String) = webView.evaluateJavaScript(script, null)

    override fun destroy() {
        webView.stopLoading()
        webView.navigationDelegate = null
    }
}

@Composable
actual fun rememberWebPageState(url: String): WebPageState = remember(url) { IosWebPageState(url) }

@Composable
actual fun WebPage(state: WebPageState, modifier: Modifier, onCreated: () -> Unit) {
    state as IosWebPageState
    UIKitView(
        factory = {
            onCreated()
            state.load()
            state.webView
        },
        modifier = modifier,
        onRelease = {
            state.exportCookies()
            state.destroy()
        },
    )
}
