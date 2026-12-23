package io.customerly.sampleapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import io.customerly.androidsdk.Customerly
import io.customerly.androidsdk.models.CustomerlySettings

class MainActivity : AppCompatActivity() {

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Customerly.load(this, CustomerlySettings(app_id = "YOUR_APP_ID"))

        Customerly.setOnMessengerInitialized {
            runOnUiThread {
                Customerly.getUnreadMessagesCount { count ->
                    findViewById<Button>(R.id.btnShowNewMessagesCount).text =
                        "${count} new message/s"
                }
                Customerly.getUnreadConversationsCount { count ->
                    findViewById<Button>(R.id.btnShowNewConversationsCount).text =
                        "${count} new conversation/s"
                }
            }
        }

        Customerly.setOnMessengerLoadFailed { failure ->
            Log.e("Customerly", "Messenger failed to load (status: ${failure.status})")
        }

        Customerly.requestNotificationPermissionIfNeeded()

        findViewById<Button>(R.id.btnOpenChat).setOnClickListener {
            Customerly.show()
        }

        findViewById<Button>(R.id.btnCloseChat).setOnClickListener {
            Customerly.hide()
        }

        findViewById<Button>(R.id.btnLoginUser).setOnClickListener {
            Customerly.update(
                CustomerlySettings(
                    app_id = "YOUR_APP_ID",
                    user_id = "123",
                    email = "user@example.com",
                    // Computed by your server, never in the app: see "Identity verification" in the README.
                    email_hash = "EMAIL_HASH_FROM_YOUR_SERVER",
                    name = "John Doe",
                )
            )
        }

        findViewById<Button>(R.id.btnLogoutUser).setOnClickListener {
            Customerly.logout()
        }

        findViewById<Button>(R.id.btnSendEvent).setOnClickListener {
            Customerly.event("sample_event")
        }

        findViewById<Button>(R.id.btnSetAttribute).setOnClickListener {
            Customerly.attribute("last_action", "attribute_set")
        }

        findViewById<Button>(R.id.btnShowNewMessage).setOnClickListener {
            Customerly.showNewMessage("i need help")
        }

        findViewById<Button>(R.id.btnSendNewMessage).setOnClickListener {
            Customerly.sendNewMessage("i need help")
        }

        findViewById<Button>(R.id.btnShowArticle).setOnClickListener {
            Customerly.showArticle(
                "getting-started-with-help-center", "this-is-your-first-articleflex"
            )
        }

        findViewById<Button>(R.id.btnRegisterLead).setOnClickListener {
            Customerly.registerLead(
                "lead@example.com",
                mapOf("source" to "android_app", "interest" to "premium_features")
            )
        }

        findViewById<Button>(R.id.btnShowNewMessagesCount).setOnClickListener {
            Customerly.getUnreadMessagesCount { count ->
                findViewById<Button>(R.id.btnShowNewMessagesCount).text = "${count} new message/s"
            }
        }

        findViewById<Button>(R.id.btnShowNewConversationsCount).setOnClickListener {
            Customerly.getUnreadConversationsCount { count ->
                findViewById<Button>(R.id.btnShowNewConversationsCount).text =
                    "${count} new conversation/s"
            }
        }
    }
}
