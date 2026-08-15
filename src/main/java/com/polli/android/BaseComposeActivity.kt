package com.polli.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.polli.android.navigation.PolliNavTransitions
import com.polli.android.settings.AppPrefs
import com.polli.android.theme.PolliWindowChrome

/** Base for Polli Compose activities — enforces themed window chrome. */
abstract class BaseComposeActivity : ComponentActivity() {

    /**
     * When true, [finish] plays the standard lab slide-out (opposite of slide-in).
     * Home / launcher roots override this to false.
     */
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
