package com.polli.android

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.polli.android.navigation.PolliNavTransitions
import com.polli.android.settings.AppPrefs
import com.polli.android.theme.PolliWindowChrome

/** AppCompat base for Compose screens that need fragment / legacy interop. */
abstract class BaseAppCompatComposeActivity : AppCompatActivity() {

    protected open val usesSlideNavigation: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PolliWindowChrome.apply(this, AppPrefs(this))
    }

    override fun onResume() {
        super.onResume()
        PolliWindowChrome.apply(this, AppPrefs(this))
    }

    override fun finish() {
        super.finish()
        if (usesSlideNavigation) {
            PolliNavTransitions.applyClose(this)
        }
    }
}
