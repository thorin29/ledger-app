package com.budget.app

import android.content.Intent
import android.os.Bundle
import android.os.Build
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.budget.app.data.AppLock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.budget.app.data.Appearance
import com.budget.app.data.EnrollLinks
import com.budget.app.data.update.UpdateNotifier
import com.budget.app.ui.AppRoot
import com.budget.app.ui.theme.BudgetTheme

// A FragmentActivity so Android's fingerprint prompt can show over it.
class MainActivity : FragmentActivity() {
    private val container get() = (application as BudgetApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        takeLink(intent)
        // The fingerprint lock: locked from the start when it's on.
        if (savedInstanceState == null) lifecycleScope.launch {
            AppLock.started(container.appLock.first())
            hideFromRecents()
        }
        setContent {
            val appearance by container.appearance.collectAsState(initial = Appearance())
            BudgetTheme(appearance) {
                AppRoot(container)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppLock.cameBack(System.currentTimeMillis())
        hideFromRecents()
    }

    override fun onStop() {
        super.onStop()
        // A trip to the fingerprint prompt or the camera isn't leaving the app.
        if (!isChangingConfigurations) AppLock.wentAway(System.currentTimeMillis())
    }

    /** With the lock on, the recent-apps view shows a blank screen (Android 13+). Screenshots still work. */
    private fun hideFromRecents() {
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(!AppLock.enabled.value)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        takeLink(intent)
    }

    private fun takeLink(intent: Intent?) {
        EnrollLinks.parse(intent?.data?.toString())?.let { container.pendingEnrollLink.value = it }
        when (intent?.getStringExtra(EXTRA_OPEN_TAB)) {
            "cards" -> container.openCards.value = true
            "insights" -> container.openInsights.value = true
        }
        intent?.removeExtra(EXTRA_OPEN_TAB)
        intent?.getStringExtra(EXTRA_LOYALTY)?.let {
            container.openLoyalty.value = it
            intent.removeExtra(EXTRA_LOYALTY)
        }
        intent?.getStringExtra(com.budget.app.data.reminders.AlertWorker.EXTRA_OPEN_SCREEN)?.let {
            container.openScreen.value = it
            intent.removeExtra(com.budget.app.data.reminders.AlertWorker.EXTRA_OPEN_SCREEN)
        }
        if (intent?.getStringExtra(UpdateNotifier.EXTRA_OPEN) == UpdateNotifier.OPEN_UPDATE) {
            container.openUpdate.value = true
            intent.removeExtra(UpdateNotifier.EXTRA_OPEN)
        }
    }

    companion object {
        /** Set by the card reminder: open on the Cards tab. */
        const val EXTRA_OPEN_TAB = "open_tab"

        /** Set by a long-press shortcut: "" opens Loyalty Cards, a card id opens that card. */
        const val EXTRA_LOYALTY = "loyalty"
    }
}
