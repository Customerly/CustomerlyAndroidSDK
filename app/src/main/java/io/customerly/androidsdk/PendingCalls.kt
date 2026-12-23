package io.customerly.androidsdk

/** The calls made while the messenger is not ready, in order. */
internal class PendingCalls {
    private class Call(val script: String, val isUiAction: Boolean)

    private val calls = mutableListOf<Call>()

    /** Returns false when the oldest call was dropped to make room. */
    fun add(script: String, isUiAction: Boolean): Boolean {
        if (isUiAction && calls.any { it.script == script }) return true

        val hasRoom = calls.size < MAX_CALLS
        if (!hasRoom) calls.removeAt(0)
        calls.add(Call(script, isUiAction))
        return hasRoom
    }

    /** What the user asked to see makes no sense once the screen is closed. */
    fun dropUiActions() {
        calls.removeAll { it.isUiAction }
    }

    fun clear() = calls.clear()

    fun drain(run: (String) -> Unit) {
        while (calls.isNotEmpty()) run(calls.removeAt(0).script)
    }

    companion object {
        // The messenger drops what exceeds a burst of 40 calls.
        const val MAX_CALLS = 40
    }
}
