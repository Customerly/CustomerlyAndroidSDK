package io.customerly.androidsdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingCallsTest {
    private val calls = PendingCalls()

    private fun drained() = mutableListOf<String>().also { list -> calls.drain { list.add(it) } }

    @Test
    fun `runs the calls once and in order`() {
        calls.add("event(1)", isUiAction = false)
        calls.add("open()", isUiAction = true)
        calls.add("event(1)", isUiAction = false)

        assertEquals(listOf("event(1)", "open()", "event(1)"), drained())
        assertEquals(emptyList<String>(), drained())
    }

    @Test
    fun `keeps a repeated UI action only once`() {
        repeat(3) { calls.add("open()", isUiAction = true) }

        assertEquals(listOf("open()"), drained())
    }

    @Test
    fun `closing the screen drops only the UI actions`() {
        calls.add("open()", isUiAction = true)
        calls.add("event(1)", isUiAction = false)
        calls.add("sendNewMessage()", isUiAction = true)

        calls.dropUiActions()

        assertEquals(listOf("event(1)"), drained())
    }

    @Test
    fun `drops the oldest call when it is full`() {
        repeat(PendingCalls.MAX_CALLS) { assertTrue(calls.add("event($it)", isUiAction = false)) }

        assertFalse(calls.add("last", isUiAction = false))

        val scripts = drained()
        assertEquals(PendingCalls.MAX_CALLS, scripts.size)
        assertEquals("event(1)", scripts.first())
        assertEquals("last", scripts.last())
    }
}
