package io.customerly.androidsdk

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalLinksTest {
    @Test
    fun `opens https links with or without a tap`() {
        assertTrue(ExternalLinks.canOpen("https", hasUserGesture = false))
        assertTrue(ExternalLinks.canOpen("HTTPS", hasUserGesture = true))
    }

    @Test
    fun `opens the other supported schemes only after a tap`() {
        listOf("http", "mailto", "tel", "sms").forEach { scheme ->
            assertTrue(scheme, ExternalLinks.canOpen(scheme, hasUserGesture = true))
            assertFalse(scheme, ExternalLinks.canOpen(scheme, hasUserGesture = false))
        }
    }

    @Test
    fun `never opens other schemes`() {
        listOf("intent", "file", "content", "javascript", "myapp", "", null).forEach { scheme ->
            assertFalse("$scheme", ExternalLinks.canOpen(scheme, hasUserGesture = true))
        }
    }
}
