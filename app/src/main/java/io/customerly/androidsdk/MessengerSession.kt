package io.customerly.androidsdk

import io.customerly.androidsdk.models.CustomerlySettings

/** What the messenger needs after its settings change. */
internal sealed class SettingsChange {
    object None : SettingsChange()
    object NewPage : SettingsChange()
    object NewSession : SettingsChange()
    data class UpdatePage(val settings: CustomerlySettings, val dropsEmailHash: Boolean) : SettingsChange()
}

/** The settings of the current user. Their events are kept apart, so each one is sent only once. */
internal class MessengerSession {
    var settings: CustomerlySettings? = null
        private set

    private var undeliveredEvents = emptyList<CustomerlySettings.Event>()
    private var lastLoadedEvents: List<CustomerlySettings.Event>? = null

    fun load(given: CustomerlySettings, isPageReady: Boolean): SettingsChange {
        val current = settings
        val isSameUser = current != null && !given.withoutBlankIdentity().isForAnotherUserThan(current)
        // Host apps repeat the same load(), for example each time an activity starts.
        val isRepeated = isSameUser && given.events == lastLoadedEvents

        val change = apply(if (isRepeated) given.copy(events = null) else given, isPageReady)
        lastLoadedEvents = given.events
        return change
    }

    fun update(given: CustomerlySettings, isPageReady: Boolean): SettingsChange {
        val change = apply(given, isPageReady)
        if (change != SettingsChange.None || !isPageReady) return change
        // Host apps also use it to refresh the messenger.
        return SettingsChange.UpdatePage(given.withoutBlankIdentity(), dropsEmailHash = false)
    }

    fun logout() {
        settings = settings?.withoutIdentity()
        undeliveredEvents = emptyList()
        lastLoadedEvents = null
    }

    fun pageSettings(): CustomerlySettings? =
        settings?.copy(events = undeliveredEvents.takeIf { it.isNotEmpty() })

    fun onPageReady() {
        undeliveredEvents = emptyList()
    }

    private fun apply(given: CustomerlySettings, isPageReady: Boolean): SettingsChange {
        val next = given.withoutBlankIdentity()
        val events = next.events.orEmpty()
        val current = settings

        if (current == null) {
            settings = next.copy(events = null)
            undeliveredEvents = events
            return SettingsChange.NewPage
        }

        if (next.isForAnotherUserThan(current)) {
            logout()
            settings = current.withoutIdentity().mergedWith(next).copy(events = null)
            undeliveredEvents = events
            return SettingsChange.NewSession
        }

        val merged = current.mergedWith(next).copy(events = null)
        if (merged == current && events.isEmpty()) return SettingsChange.None

        settings = merged
        if (isPageReady) {
            return SettingsChange.UpdatePage(next, current.email_hash != null && merged.email_hash == null)
        }
        // A queued update would identify the user after the queued events, and they would be lost.
        undeliveredEvents = undeliveredEvents + events
        return SettingsChange.NewPage
    }
}
