package io.customerly.androidsdk

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MessengerActivity : AppCompatActivity() {
    enum class ExtraKey {
        CONVERSATION_ID, ACTION
    }

    enum class Action {
        HIDE
    }

    companion object {
        private var currentInstance: MessengerActivity? = null

        fun isActivityRunning(): Boolean = currentInstance?.isFinishing == false
        fun getCurrentInstance(): MessengerActivity? = currentInstance
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentInstance = this

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                Customerly.back()
            }
        })

        if (intent.getStringExtra(ExtraKey.ACTION.name) == Action.HIDE.name) {
            finish()
            return
        }

        // Check if we have a message from the notification
        val conversationId = intent.getIntExtra(ExtraKey.CONVERSATION_ID.name, -1)
        if (conversationId != -1) {
            Customerly.navigateToConversation(conversationId)
        }

        val rootLayout = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val webView = Customerly.getOrCreateWebView()
        if (webView != null) {
            // Remove from previous parent to avoid crash
            (webView.parent as? ViewGroup)?.removeView(webView)

            rootLayout.addView(
                webView, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        } else {
            CustomerlyLog.e("WebView was null in MessengerActivity")
            finish()
            return
        }

        setContentView(rootLayout)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (currentInstance === this) {
            currentInstance = null
        }
    }

    // The file-attachment flow relies on the classic result API because the
    // WebChromeClient file chooser is launched on demand from the SDK singleton.
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Customerly.handleActivityResult(requestCode, resultCode, data)
    }
}
