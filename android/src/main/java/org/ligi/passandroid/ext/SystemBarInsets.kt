package org.ligi.passandroid.ext

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Android 15+ draws every app edge to edge once it targets SDK 35+. Keep the old layout instead:
 * pad each activity's content by the system bars and display cutout, so toolbars, lists and
 * buttons never sit under the status or navigation bar. The window background shows behind the bars.
 */
object SystemBarInsets : Application.ActivityLifecycleCallbacks {

    fun install(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    fun apply(activity: Activity) {
        val content = activity.findViewById<View>(android.R.id.content) ?: return
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(content)
    }

    override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) = apply(activity)

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        // onActivityPostCreated exists from API 29; edge-to-edge is only enforced from API 35
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) activity.window.decorView.post { apply(activity) }
    }

    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
