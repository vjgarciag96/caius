package com.vicgarci.caius.browser

import java.net.URLEncoder

/**
 * Turns whatever the user typed into the address bar into a URL to load:
 * a real URL is loaded as-is, something that looks like a host gets "https://",
 * and everything else becomes a search.
 *
 * Pure Kotlin with no Android dependencies, so it is unit-testable on the JVM.
 */
object UrlResolver {
    const val SEARCH_URL = "https://duckduckgo.com/?q="
    const val HOME_URL = "https://duckduckgo.com"

    private val knownSchemes = setOf("http", "https", "about", "data", "file", "javascript")

    private val schemePrefix = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):")

    // example.com, sub.example.co.uk:8080/path?q=1
    private val hostLike = Regex("""^[^\s/?#:]+\.[a-zA-Z]{2,}(:\d+)?([/?#].*)?$""")

    // localhost, localhost:3000/path
    private val localhost = Regex("""^localhost(:\d+)?([/?#].*)?$""", RegexOption.IGNORE_CASE)

    // 192.168.1.10, 10.0.2.2:8080/path
    private val ipv4 = Regex("""^(\d{1,3}\.){3}\d{1,3}(:\d+)?([/?#].*)?$""")

    fun resolve(input: String): String? {
        val text = input.trim()
        return when {
            text.isEmpty() -> null
            hasKnownScheme(text) -> text
            text.any(Char::isWhitespace) -> search(text)
            localhost.matches(text) || ipv4.matches(text) -> "http://$text"
            hostLike.matches(text) -> "https://$text"
            else -> search(text)
        }
    }

    private fun hasKnownScheme(text: String): Boolean =
        schemePrefix.find(text)?.let { it.groupValues[1].lowercase() in knownSchemes } == true

    private fun search(query: String): String = SEARCH_URL + URLEncoder.encode(query, "UTF-8")
}
