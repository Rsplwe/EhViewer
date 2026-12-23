package com.ehviewer.core.network

import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.http.parseClientCookiesHeader
import io.ktor.http.renderSetCookieHeader
import platform.Foundation.NSHTTPCookie
import platform.Foundation.NSHTTPCookieStorage
import platform.Foundation.NSURL

private const val ONE_YEAR_IN_SECONDS = 365 * 24 * 60 * 60

class IosCookieManager : CookieManager {
    private val storage = NSHTTPCookieStorage.sharedHTTPCookieStorage

    private fun Url.toNSURL() = NSURL(string = toString())

    override fun getCookies(url: Url): Map<String, String>? {
        val cookies = storage.cookiesForURL(url.toNSURL())?.map { it as NSHTTPCookie }
        if (cookies.isNullOrEmpty()) return null
        return parseClientCookiesHeader(cookies.joinToString("; ") { "${it.name}=${it.value}" })
    }

    override fun setCookie(url: Url, cookie: Cookie) {
        // Session cookies are dropped when the process exits, while the Android CookieManager persists them
        val isSession = cookie.maxAge == null && cookie.expires == null
        val persisted = if (isSession) cookie.copy(maxAge = ONE_YEAR_IN_SECONDS) else cookie
        val nsUrl = url.toNSURL()
        val headers = mapOf<Any?, String>("Set-Cookie" to renderSetCookieHeader(persisted))
        storage.setCookies(NSHTTPCookie.cookiesWithResponseHeaderFields(headers, nsUrl), nsUrl, null)
    }

    override fun removeAllCookies() {
        storage.cookies?.forEach { storage.deleteCookie(it as NSHTTPCookie) }
    }

    override fun flush() = Unit
}

actual fun getCookieManager(): CookieManager = IosCookieManager()
