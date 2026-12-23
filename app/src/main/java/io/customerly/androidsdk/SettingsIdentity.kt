package io.customerly.androidsdk

import io.customerly.androidsdk.models.CustomerlySettings

internal fun CustomerlySettings.withoutIdentity(): CustomerlySettings = copy(
    user_id = null,
    name = null,
    email = null,
    email_hash = null,
    events = null,
    attributes = null,
    company = null
)

/** Same rule as `customerly.update()` in the messenger: the omitted fields keep their value. */
internal fun CustomerlySettings.mergedWith(next: CustomerlySettings): CustomerlySettings =
    CustomerlySettings(
        app_id = next.app_id,
        accentColor = next.accentColor ?: accentColor,
        contrastColor = next.contrastColor ?: contrastColor,
        attachmentsAvailable = next.attachmentsAvailable ?: attachmentsAvailable,
        singleConversation = next.singleConversation ?: singleConversation,
        user_id = next.user_id ?: user_id,
        name = next.name ?: name,
        email = next.email ?: email,
        email_hash = next.email_hash ?: email_hash,
        events = next.events ?: events,
        last_page_viewed = next.last_page_viewed ?: last_page_viewed,
        force_lead = next.force_lead ?: force_lead,
        attributes = next.attributes ?: attributes,
        company = next.company ?: company
    )

/**
 * The user id decides alone when both sides have one, so a user can change email. Settings with
 * no comparable field are a partial update of the current user, not a different one.
 */
internal fun CustomerlySettings.isForAnotherUserThan(current: CustomerlySettings): Boolean {
    if (app_id != current.app_id) return true

    val userId = user_id.normalized()
    val currentUserId = current.user_id.normalized()
    if (userId != null && currentUserId != null) return userId != currentUserId

    val email = email.normalized()
    val currentEmail = current.email.normalized()
    return email != null && currentEmail != null && !email.equals(currentEmail, ignoreCase = true)
}

internal fun CustomerlySettings.isIdentityUnverified(): Boolean =
    (user_id.normalized() != null || email.normalized() != null) && email_hash.normalized() == null

private fun String?.normalized(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
