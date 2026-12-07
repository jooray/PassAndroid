package org.ligi.passandroid.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.ligi.passandroid.R
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassLocation
import java.io.UnsupportedEncodingException
import java.net.URLEncoder

fun Activity.showNavigateToLocationsDialog(pass: Pass, finishOnDone: Boolean) {
    val locations = pass.locations

    when {
        locations.isEmpty() -> done(this, finishOnDone)
        locations.size == 1 -> {
            startIntentForLocation(this, locations.first(), pass)
            done(this, finishOnDone)
        }
        locations.size > 1 -> {
            val locationDescriptions = locations.map { it.getNameWithFallback(pass) }.toTypedArray()
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.choose_location))
                .setItems(locationDescriptions) { _, which ->
                    startIntentForLocation(this, locations[which], pass)
                    done(this, finishOnDone)
                }
                .show()
        }
    }
}

private fun done(activity: Activity, finishOnDone: Boolean) {
    if (finishOnDone) {
        activity.finish()
    }
}

private fun startIntentForLocation(activity: Activity, location: PassLocation, pass: Pass) {
    val description = getEncodedDescription(location, pass)
    val latAndLonStr = location.getCommaSeparated()

    val geoIntent = Intent(Intent.ACTION_VIEW, "geo:$latAndLonStr?q=$latAndLonStr($description)".toUri())
    try {
        activity.startActivity(geoIntent)
    } catch (e: ActivityNotFoundException) {
        val osmUrl = "https://www.openstreetmap.org/?mlat=${location.lat}&mlon=${location.lon}#map=16/${location.lat}/${location.lon}"
        val webIntent = Intent(Intent.ACTION_VIEW, osmUrl.toUri())
        try {
            activity.startActivity(webIntent)
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(activity, R.string.no_browser_found, Toast.LENGTH_SHORT).show()
        }
    }
}

private fun getEncodedDescription(location: PassLocation, pass: Pass) = try {
    URLEncoder.encode(location.getNameWithFallback(pass), "UTF-8")
} catch (e1: UnsupportedEncodingException) {
    ""
}
