package com.vicgarci.caius.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlResolverTest {
    @Test
    fun `blank input resolves to nothing`() {
        assertNull(UrlResolver.resolve("   "))
    }

    @Test
    fun `full url is loaded as typed`() {
        assertEquals("https://example.com/a?b=c", UrlResolver.resolve("https://example.com/a?b=c"))
    }

    @Test
    fun `bare host gets https`() {
        assertEquals("https://example.com", UrlResolver.resolve("example.com"))
    }

    @Test
    fun `host with port and path gets https`() {
        assertEquals("https://sub.example.co.uk:8080/x", UrlResolver.resolve("sub.example.co.uk:8080/x"))
    }

    @Test
    fun `localhost gets http`() {
        assertEquals("http://localhost:3000/", UrlResolver.resolve("localhost:3000/"))
    }

    @Test
    fun `ip address gets http`() {
        assertEquals("http://10.0.2.2:8080", UrlResolver.resolve("10.0.2.2:8080"))
    }

    @Test
    fun `words become a search`() {
        assertEquals("https://duckduckgo.com/?q=caius+the+monarch", UrlResolver.resolve("caius the monarch"))
    }

    @Test
    fun `single word without a dot becomes a search`() {
        assertEquals("https://duckduckgo.com/?q=kotlin", UrlResolver.resolve("kotlin"))
    }

    @Test
    fun `text with a dot and spaces becomes a search`() {
        assertEquals("https://duckduckgo.com/?q=what+is+example.com", UrlResolver.resolve("what is example.com"))
    }

    @Test
    fun `host with a space in its path becomes a search`() {
        assertEquals("https://duckduckgo.com/?q=example.com%2Fa+b", UrlResolver.resolve("example.com/a b"))
    }

    @Test
    fun `about blank is loaded as typed`() {
        assertEquals("about:blank", UrlResolver.resolve("about:blank"))
    }

    @Test
    fun `scheme in capitals is loaded as typed`() {
        assertEquals("HTTPS://example.com", UrlResolver.resolve("HTTPS://example.com"))
    }

    @Test
    fun `data url is loaded as typed`() {
        assertEquals("data:text/html,<h1>hi</h1>", UrlResolver.resolve("data:text/html,<h1>hi</h1>"))
    }

    @Test
    fun `file url is loaded as typed`() {
        assertEquals("file:///android_asset/page.html", UrlResolver.resolve("file:///android_asset/page.html"))
    }

    @Test
    fun `javascript url is loaded as typed`() {
        assertEquals("javascript:alert(1)", UrlResolver.resolve("javascript:alert(1)"))
    }

    @Test
    fun `unknown scheme becomes a search`() {
        assertEquals(
            "https://duckduckgo.com/?q=mailto%3Asomeone%40example.com",
            UrlResolver.resolve("mailto:someone@example.com"),
        )
    }

    @Test
    fun `localhost in capitals gets http`() {
        assertEquals("http://LOCALHOST:3000", UrlResolver.resolve("LOCALHOST:3000"))
    }

    @Test
    fun `non ascii search is encoded as utf 8`() {
        assertEquals("https://duckduckgo.com/?q=caf%C3%A9", UrlResolver.resolve("café"))
    }

    @Test
    fun `host with a one letter top level domain becomes a search`() {
        assertEquals("https://duckduckgo.com/?q=a.b", UrlResolver.resolve("a.b"))
    }
}
