package io.customerly.androidsdk

import io.customerly.androidsdk.models.CustomerlySettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsIdentityTest {
    private val anonymous = CustomerlySettings(app_id = "APP", accentColor = "#fff")
    private val ada = anonymous.copy(
        user_id = "1",
        email = "ada@example.com",
        email_hash = "hash",
        name = "Ada",
        attributes = mapOf("plan" to "pro"),
        events = listOf(CustomerlySettings.Event("signup")),
        company = CustomerlySettings.Company("c1", "Acme")
    )

    private fun settings(userId: String? = null, email: String? = null, appId: String = "APP") =
        CustomerlySettings(app_id = appId, user_id = userId, email = email)

    @Test
    fun `withoutIdentity keeps only the settings that are not about the user`() {
        assertEquals(anonymous, ada.withoutIdentity())
    }

    @Test
    fun `mergedWith keeps the omitted fields and replaces the given ones`() {
        val merged = ada.mergedWith(settings(userId = "1").copy(name = "Ada L."))

        assertEquals(ada.copy(name = "Ada L."), merged)
    }

    @Test
    fun `mergedWith drops the hash of the previous email`() {
        val newEmail = settings(userId = "1", email = "new@example.com")

        assertNull(ada.mergedWith(newEmail).email_hash)
        assertEquals("new", ada.mergedWith(newEmail.copy(email_hash = "new")).email_hash)
        assertEquals("hash", ada.mergedWith(settings(email = "ADA@example.com")).email_hash)
        assertEquals("hash", ada.mergedWith(settings(userId = "1")).email_hash)
    }

    @Test
    fun `a different user id or email is another user`() {
        assertTrue(settings(userId = "2").isForAnotherUserThan(ada))
        assertTrue(settings(userId = "2", email = "ada@example.com").isForAnotherUserThan(ada))
        assertTrue(settings(email = "bob@example.com").isForAnotherUserThan(ada))
        assertTrue(settings(userId = "1", appId = "OTHER").isForAnotherUserThan(ada))
    }

    @Test
    fun `the same user with a new email is not another user`() {
        assertFalse(settings(userId = "1", email = "new@example.com").isForAnotherUserThan(ada))
        assertFalse(settings(email = " ADA@example.com ").isForAnotherUserThan(ada))
    }

    @Test
    fun `a login and a partial update are not another user`() {
        assertFalse(ada.isForAnotherUserThan(anonymous))
        assertFalse(anonymous.isForAnotherUserThan(ada))
        assertFalse(settings(userId = " ").isForAnotherUserThan(ada))
    }

    @Test
    fun `only an identity without a hash is unverified`() {
        assertTrue(settings(userId = "1").isIdentityUnverified())
        assertTrue(settings(email = "ada@example.com").copy(email_hash = " ").isIdentityUnverified())
        assertFalse(ada.isIdentityUnverified())
        assertFalse(anonymous.isIdentityUnverified())
        assertFalse(ada.mergedWith(settings(userId = "1")).isIdentityUnverified())
        assertTrue(ada.mergedWith(settings(userId = "1", email = "new@example.com")).isIdentityUnverified())
    }
}
