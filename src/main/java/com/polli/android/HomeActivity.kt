package com.polli.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.polli.android.home.AndroidHomeScreen
import com.polli.android.navigation.AppNav
import com.polli.android.navigation.PolliNavTransitions
import com.polli.android.navigation.ShareRelay
import com.polli.android.onboarding.WelcomeActivity
import com.polli.android.permissions.BackgroundSetup
import com.polli.android.profiles.ProfilesActivity
import com.polli.android.settings.AppPrefs
import com.polli.android.settings.AppSettingsNotifier
import com.polli.android.theme.PolliTheme
import com.polli.android.platform.EngineBridge

open class HomeActivity : BaseComposeActivity() {

    override val usesSlideNavigation: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!EngineBridge.isConfigured(this)) {
            startActivity(WelcomeActivity.intent(this))
            finish()
            return
        }
        BackgroundSetup.handleHomeIntent(this, intent)
        setContent {
            val prefs = remember { AppPrefs(this@HomeActivity) }
            val settingsTick = AppSettingsNotifier.generation
            PolliTheme(prefs = prefs, uiScaleRevision = settingsTick) {
                val dc = EngineBridge.getContext(this)
                AndroidHomeScreen(
                    profileName = dc.getConfig(EngineBridge.CONFIG_DISPLAY_NAME).ifBlank { "Profile" },
                    profileSeed = dc.getConfig(EngineBridge.CONFIG_CONFIGURED_ADDRESS).ifBlank { "me" },
                    shareRelayTitle = ShareRelay.relayTitle(this@HomeActivity),
                    onProfileClick = {
                        PolliNavTransitions.start(
                            this,
                            Intent(this, ProfilesActivity::class.java),
                        )
                    },
                    onPlusClick = { AppNav.openNewConversation(this) },
                    onChatClick = { chatId ->
                        if (ShareRelay.isActive(this)) {
                            ShareRelay.openChat(this, chatId)
                        } else {
                            AppNav.openChat(this, chatId)
                        }
                    },
                    onChannelClick = { chatId ->
                        if (ShareRelay.isActive(this)) {
                            ShareRelay.openChat(this, chatId)
                        } else {
                            AppNav.openChat(this, chatId)
                        }
                    },
                    onArchiveClick = { AppNav.openArchive(this) },
                    onNewNote = { AppNav.openNewNote(this) },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        BackgroundSetup.handleHomeIntent(this, intent)
    }

    override fun onResume() {
        super.onResume()
        // Prefer AppSettingsNotifier for scale/accent — resume remount caused home load glitches.
        BackgroundSetup.updateReminders(this)
    }
}
