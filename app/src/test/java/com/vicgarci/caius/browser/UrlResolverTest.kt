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
        assertEquals(UrlResolver.SEARCH_URL + "caius+the+monarch", UrlResolver.resolve("caius the monarch"))
    }

    @Test
    fun `single word without a dot becomes a search`() {
        assertEquals(UrlResolver.SEARCH_URL + "kotlin", UrlResolver.resolve("kotlin"))
    }

    @Test
    fun `text with a dot and spaces becomes a search`() {
        assertEquals(UrlResolver.SEARCH_URL + "what+is+example.com", UrlResolver.resolve("what is example.com"))
    }

    @Test
    fun `host with a space in its path becomes a search`() {
        assertEquals(UrlResolver.SEARCH_URL + "example.com%2Fa+b", UrlResolver.resolve("example.com/a b"))
    }

    @Test
    fun `about blank is loaded as typed`() {
        assertEquals("about:blank", UrlResolver.resolve("about:blank"))
    }
}
