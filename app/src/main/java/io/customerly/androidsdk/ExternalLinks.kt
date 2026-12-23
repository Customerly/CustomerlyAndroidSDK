package io.customerly.androidsdk

internal object ExternalLinks {
    // Video calls are opened by the messenger after a request, when the tap may have already expired.
    private const val SCHEME_WITHOUT_GESTURE = "https"
    private val SCHEMES_WITH_GESTURE = setOf("http", "mailto", "tel", "sms")

    fun canOpen(scheme: String?, hasUserGesture: Boolean): Boolean {
        val normalized = scheme?.lowercase()
        return normalized == SCHEME_WITHOUT_GESTURE || (hasUserGesture && normalized in SCHEMES_WITH_GESTURE)
    }
}
