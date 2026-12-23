package io.customerly.androidsdk

import org.junit.Assert.assertEquals
import org.junit.Test

class JSBridgeTest {
    private var opened = 0
    private val bridge = JSBridge { _, _, _, _ -> }.apply {
        setCallback("onChatOpened", object : CustomerlyCallback {
            override fun onChatOpened() {
                opened++
            }
        })
    }
    private val message = """{"type":"onChatOpened"}"""

    @Test
    fun `dispatches the messages of the current page`() {
        bridge.postMessage(bridge.startPage(), message)

        assertEquals(1, opened)
    }

    @Test
    fun `ignores messages without the token of the page`() {
        bridge.postMessage(null, message)
        bridge.startPage()
        bridge.postMessage(null, message)
        bridge.postMessage("wrong", message)

        assertEquals(0, opened)
    }

    @Test
    fun `ignores the messages of a previous page`() {
        val previous = bridge.startPage()
        bridge.startPage()

        bridge.postMessage(previous, message)

        assertEquals(0, opened)
    }
}
