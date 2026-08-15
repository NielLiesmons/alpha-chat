package com.polli.android.navigation

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.polli.android.R

/**
 * Shared activity enter/exit transitions.
 *
 * Open: new screen slides in from the right; underlying fades/scales slightly.
 * Close: opposite — exiting screen slides out to the right (slightly faster);
 * underlying restores with fade/scale.
 *
 * Applied for in-app back buttons (via [Activity.finish]) and system back /
 * predictive back, because both end in [Activity.finish].
 */
object PolliNavTransitions {

    fun applyOpen(context: Context) {
        if (!AppNav.useLabUi()) return
        val activity = context as? Activity ?: return
        activity.overridePendingTransition(R.anim.slide_from_right, R.anim.fade_scale_out)
    }

    fun applyClose(activity: Activity) {
        if (!AppNav.useLabUi()) return
        activity.overridePendingTransition(R.anim.fade_scale_in, R.anim.slide_to_right_fast)
    }

    /** startActivity + open transition. */
    fun start(context: Context, intent: Intent) {
        context.startActivity(intent)
        applyOpen(context)
    }

    /**
     * Replace the current screen with [intent]: open the next screen with the
     * standard slide-in. Call after [Activity.finish] so open wins over close.
     */
    fun startReplacing(activity: Activity, intent: Intent) {
        activity.startActivity(intent)
        activity.finish()
        applyOpen(activity)
    }
}
