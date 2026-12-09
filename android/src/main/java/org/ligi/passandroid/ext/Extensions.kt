package org.ligi.passandroid.ext

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.core.net.toUri
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Small helpers that replace the unmaintained org.ligi KAXT / KAXTUI libraries.

fun Context.startActivityFromClass(activityClass: Class<out Activity>) {
    startActivity(Intent(this, activityClass))
}

fun Context.startActivityFromURL(url: String) {
    startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
}

fun EditText.doAfterEdit(block: (Editable) -> Unit) {
    doAfterTextChanged { it?.let(block) }
}

fun Context.inflate(@LayoutRes layout: Int): View = LayoutInflater.from(this).inflate(layout, null)

fun Dialog.dismissIfShowing() {
    if (isShowing) dismiss()
}

fun Context.alert(@StringRes message: Int, @StringRes title: Int? = null, onOK: (() -> Unit)? = null) {
    MaterialAlertDialogBuilder(this).apply {
        setMessage(message)
        title?.let { setTitle(it) }
        setPositiveButton(android.R.string.ok) { _, _ -> onOK?.invoke() }
        if (onOK != null) setOnCancelListener { onOK() }
    }.show()
}

/** Keeps the activity in its current orientation. */
fun Activity.disableRotation() {
    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
}

/** Locks to portrait or landscape (a Configuration.ORIENTATION_* value), letting the sensor pick the side. */
fun Activity.lockOrientation(orientation: Int) {
    requestedOrientation = if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    } else {
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    }
}

/** Parses "#rrggbb", "#aarrggbb" and the pkpass "rgb(r, g, b)" style; [default] when it cannot. */
fun String?.parseColor(default: Int): Int {
    val value = this?.trim() ?: return default
    RGB_STYLE.matchEntire(value)?.let { match ->
        val (r, g, b) = match.destructured
        return try {
            Color.rgb(r.toInt().coerceIn(0, 255), g.toInt().coerceIn(0, 255), b.toInt().coerceIn(0, 255))
        } catch (e: NumberFormatException) {
            default
        }
    }
    if (value.startsWith("#")) {
        return try {
            Color.parseColor(value)
        } catch (e: IllegalArgumentException) {
            default
        }
    }
    return default
}

private val RGB_STYLE = Regex("""rgba? *\( *([0-9]+) *, *([0-9]+) *, *([0-9]+) *(?:, *[0-9.]+ *)?\)""")
