package org.ligi.passandroid.testutil

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.test.espresso.intent.Intents
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.ActivityTestRule
import java.io.File

// In-repo replacements for the unmaintained org.ligi:trulesk and LinkedIn test-butler.

@Suppress("DEPRECATION")
open class TruleskActivityRule<T : Activity>(
    activityClass: Class<T>,
    autoLaunch: Boolean = true,
    private val beforeActivity: () -> Unit = {}
) : ActivityTestRule<T>(activityClass, false, autoLaunch) {

    override fun beforeActivityLaunched() {
        super.beforeActivityLaunched()
        beforeActivity()
    }

    fun launchActivity(): T = launchActivity(null)

    /** Saves a screenshot to the app's external files dir, under screenshots/. */
    fun screenShot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        val dir = File(instrumentation.targetContext.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}

/** Like [TruleskActivityRule], with Espresso-Intents recording while the activity runs. */
open class TruleskIntentRule<T : Activity>(
    activityClass: Class<T>,
    autoLaunch: Boolean = true,
    beforeActivity: () -> Unit = {}
) : TruleskActivityRule<T>(activityClass, autoLaunch, beforeActivity) {

    override fun afterActivityLaunched() {
        Intents.init()
        super.afterActivityLaunched()
    }

    override fun afterActivityFinished() {
        super.afterActivityFinished()
        Intents.release()
    }
}

fun grantPermission(context: Context, permission: String) {
    // permissions capped by maxSdkVersion are not grantable on newer Android; nothing to do then
    runCatching {
        InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(context.packageName, permission)
    }
}
