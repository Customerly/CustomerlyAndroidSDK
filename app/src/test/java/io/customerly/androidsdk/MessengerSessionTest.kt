package io.customerly.androidsdk

import io.customerly.androidsdk.models.CustomerlySettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.json.JSONObject
import org.junit.Test

class MessengerSessionTest {
    private val signup = CustomerlySettings.Event("signup")
    private val purchase = CustomerlySettings.Event("purchase")
    private val guest = CustomerlySettings(app_id = "APP")
    private val ada = guest.copy(user_id = "1", email = "ada@example.com", email_hash = "hash", events = listOf(signup))
    private val session = MessengerSession()

    private fun loadedWith(settings: CustomerlySettings) {
        session.load(settings, isPageReady = false)
        session.onPageReady()
    }

    @Test
    fun `the first load needs a page with its events`() {
        assertEquals(SettingsChange.NewPage, session.load(ada, isPageReady = false))
        assertEquals(ada, session.pageSettings())
    }

    @Test
    fun `a repeated load changes nothing and does not send its events again`() {
        loadedWith(ada)
        session.update(guest.copy(events = listOf(purchase)), isPageReady = true)

        assertEquals(SettingsChange.None, session.load(ada, isPageReady = true))
        assertNull(session.pageSettings()?.events)
    }

    @Test
    fun `an update before the page is ready goes into a new page, with its events only once`() {
        session.load(guest.copy(events = listOf(signup)), isPageReady = false)

        val change = session.update(ada.copy(events = listOf(purchase)), isPageReady = false)

        assertEquals(SettingsChange.NewPage, change)
        assertEquals(ada.copy(events = listOf(signup, purchase)), session.pageSettings())
        session.onPageReady()
        assertNull(session.pageSettings()?.events)
    }

    @Test
    fun `an update of a ready page is always sent, and its events don't go into the next page`() {
        loadedWith(ada)
        val given = guest.copy(events = listOf(purchase))

        assertEquals(SettingsChange.UpdatePage(given, false), session.update(given, isPageReady = true))
        assertEquals(SettingsChange.UpdatePage(guest, false), session.update(guest, isPageReady = true))
        assertNull(session.pageSettings()?.events)
    }

    @Test
    fun `an unchanged update keeps the page that is loading`() {
        session.load(ada, isPageReady = false)

        assertEquals(SettingsChange.None, session.update(guest, isPageReady = false))
    }

    @Test
    fun `another user starts a new session with only its own data`() {
        loadedWith(ada.copy(name = "Ada"))
        val bob = guest.copy(user_id = "2", events = listOf(signup))

        assertEquals(SettingsChange.NewSession, session.load(bob, isPageReady = true))
        assertEquals(bob, session.pageSettings())
    }

    @Test
    fun `logout forgets the user and lets the same load identify it again`() {
        loadedWith(ada)

        session.logout()

        assertEquals(guest, session.pageSettings())
        assertTrue(session.load(ada, isPageReady = false) is SettingsChange.NewPage)
        assertEquals(ada, session.pageSettings())
    }

    @Test
    fun `blank values do not replace the identity`() {
        loadedWith(ada)
        session.update(guest.copy(user_id = "", email = " "), isPageReady = true)

        assertEquals("1", session.settings?.user_id)
        assertEquals(SettingsChange.NewSession, session.update(guest.copy(user_id = "2"), isPageReady = true))
    }

    @Test
    fun `an update tells the page to forget the old hash and the old events`() {
        loadedWith(ada)
        val change = session.update(guest.copy(user_id = "1", email = "new@example.com"), isPageReady = true)

        val json = JSONObject(Customerly.serializeUpdate(change as SettingsChange.UpdatePage))

        assertTrue(json.isNull("email_hash") && json.has("email_hash"))
        assertEquals(0, json.getJSONArray("events").length())
    }

    @Test
    fun `an update without a hash leaves the current one`() {
        loadedWith(ada)
        val change = session.update(guest.copy(name = "Ada"), isPageReady = true)

        assertFalse(JSONObject(Customerly.serializeUpdate(change as SettingsChange.UpdatePage)).has("email_hash"))
    }

    @Test
    fun `recognizes the scripts the messenger can't start without`() {
        assertTrue(Customerly.isMessengerScript("https://messenger.customerly.io/launcher.js"))
        assertTrue(Customerly.isMessengerScript("https://messenger.customerly.io/assets/index-CUmz3ILF.js"))
        assertFalse(Customerly.isMessengerScript("https://messenger.customerly.io/assets/esm/index-CUmz3ILF.js"))
        assertFalse(Customerly.isMessengerScript("https://example.com/launcher.js"))
        assertFalse(Customerly.isMessengerScript(null))
    }
}
