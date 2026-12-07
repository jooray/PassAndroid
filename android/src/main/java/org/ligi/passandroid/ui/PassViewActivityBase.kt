package org.ligi.passandroid.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.graphics.scale
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.ligi.passandroid.R
import org.ligi.passandroid.model.InputStreamWithSource
import org.ligi.passandroid.model.PassBitmapDefinitions.BITMAP_ICON
import org.ligi.passandroid.model.State
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.ui.UnzipPassController.InputStreamUnzipControllerSpec
import java.io.IOException

@SuppressLint("Registered")
open class PassViewActivityBase : PassAndroidActivity() {

    lateinit var currentPass: Pass
    private var fullBrightnessSet = false

    protected fun hasCurrentPass(): Boolean = ::currentPass.isInitialized

    override fun onCreate(savedInstanceState: Bundle?) {
        // Always render pass viewing and fullscreen barcode in crisp Light Mode for reliable scanning
        delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_NO
        super.onCreate(savedInstanceState)

        updateCurrentPass()
    }

    override fun onPause() {
        super.onPause()
        if (::currentPass.isInitialized) {
            State.lastSelectedPassUUID = currentPass.id
        }
    }

    override fun onResume() {
        super.onResume()

        if (!::currentPass.isInitialized) {
            return
        }

        configureActionBar()

        if (settings.isAutomaticLightEnabled()) {
            setToFullBrightness()
        }
    }

    private fun updateCurrentPass() {
        val uuid = intent.getStringExtra(EXTRA_KEY_UUID)

        if (uuid != null) {
            passStore.currentPass = passStore.getPassbookForId(uuid)
        }

        if (passStore.currentPass == null) {
            passStore.currentPass = passStore.getPassbookForId(State.lastSelectedPassUUID)
        }

        if (passStore.currentPass == null) {
            tracker.trackException("pass not present in $this", false)
            finish()
            return
        }

        currentPass = passStore.currentPass!!
    }

    protected fun configureActionBar() {
        supportActionBar?.setHomeButtonEnabled(true)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    protected open fun refresh() {
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.activity_pass_view, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val res = super.onPrepareOptionsMenu(menu)
        menu.findItem(R.id.menu_light)?.isVisible = !fullBrightnessSet
        menu.findItem(R.id.menu_print)?.isVisible = Build.VERSION.SDK_INT >= 19
        if (::currentPass.isInitialized) {
            val archiveTopic = getString(R.string.topic_archive)
            val newTopic = getString(R.string.topic_new)
            val isArchived = passStore.classifier.getTopic(currentPass, "") == archiveTopic
            menu.findItem(R.id.menu_archive)?.title = if (isArchived) {
                getString(R.string.swipe_move_to, newTopic)
            } else {
                getString(R.string.pass_action_archive)
            }
        }
        return res
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (::currentPass.isInitialized && PassMenuOptions(this, currentPass).process(item)) {
            return true
        }

        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }

            R.id.menu_light -> {
                setToFullBrightness()
                true
            }

            R.id.install_shortcut -> {
                createShortcut()
                true
            }

            R.id.menu_update -> {
                updatePassAsync()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun createShortcut() {
        if (!::currentPass.isInitialized) return
        val passBitmap = currentPass.getBitmap(passStore, BITMAP_ICON)
        val shortcutIcon = passBitmap?.scale(128, 128, filter = true)
            ?: BitmapFactory.decodeResource(resources, R.drawable.ic_launcher)
        val name: CharSequence = currentPass.description.let {
            if (it.isNullOrEmpty()) "pass" else it
        }

        val targetIntent = Intent(this, PassViewActivity::class.java)
            .setAction(Intent.ACTION_MAIN)
            .putExtra(EXTRA_KEY_UUID, currentPass.id)
        val shortcutInfo = ShortcutInfoCompat.Builder(this, "shortcut_${currentPass.id}")
            .setIntent(targetIntent)
            .setShortLabel(name)
            .setIcon(IconCompat.createWithBitmap(shortcutIcon))
            .build()
        ShortcutManagerCompat.requestPinShortcut(this, shortcutInfo, null)
    }

    private fun updatePassAsync() {
        if (!::currentPass.isInitialized) return
        val pass = currentPass

        val dlg: AlertDialog = MaterialAlertDialogBuilder(this)
            .setMessage(R.string.downloading_new_pass_version)
            .setCancelable(false)
            .show()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val url = "${pass.webServiceURL}/v1/passes/${pass.passIdent}/${pass.serial}"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "ApplePass ${pass.authToken}")
                    .build()

                client.newCall(request).execute().use { response ->
                    val body = response.body()
                    if (!response.isSuccessful || body == null) {
                        throw IOException("HTTP ${response.code()}")
                    }
                    val inputStreamWithSource = InputStreamWithSource(url, body.byteStream())
                    val spec = InputStreamUnzipControllerSpec(
                        inputStreamWithSource,
                        this@PassViewActivityBase,
                        passStore,
                        object : UnzipPassController.SuccessCallback {
                            override fun call(uuid: String) {
                                runOnUiThread {
                                    if (isFinishing || isDestroyed) return@runOnUiThread
                                    dlg.dismiss()
                                    if (currentPass.id != uuid) {
                                        passStore.deletePassWithId(currentPass.id)
                                    }
                                    val newPass = passStore.getPassbookForId(uuid)
                                    if (newPass != null) {
                                        passStore.currentPass = newPass
                                        currentPass = newPass
                                        refresh()
                                        Snackbar.make(findViewById(android.R.id.content), R.string.pass_updated, Snackbar.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        object : UnzipPassController.FailCallback {
                            override fun fail(reason: String) {
                                runOnUiThread {
                                    if (isFinishing || isDestroyed) return@runOnUiThread
                                    dlg.dismiss()
                                    MaterialAlertDialogBuilder(this@PassViewActivityBase)
                                        .setMessage(getString(R.string.pass_update_failed, reason))
                                        .setPositiveButton(android.R.string.ok, null)
                                        .show()
                                }
                            }
                        }
                    )
                    spec.overwrite = true
                    UnzipPassController.processInputStream(spec)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (!isFinishing && !isDestroyed) {
                        dlg.dismiss()
                        MaterialAlertDialogBuilder(this@PassViewActivityBase)
                            .setMessage(getString(R.string.pass_update_failed, e.localizedMessage ?: e.toString()))
                            .setPositiveButton(android.R.string.ok, null)
                            .show()
                    }
                }
            }
        }
    }

    protected fun setToFullBrightness() {
        val win = window
        val params = win.attributes
        params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        win.attributes = params
        fullBrightnessSet = true
        invalidateOptionsMenu()
    }

    companion object {

        const val EXTRA_KEY_UUID = "uuid"

        fun mightPassBeAbleToUpdate(pass: Pass?): Boolean {
            return pass?.webServiceURL != null && pass.passIdent != null && pass.serial != null
        }
    }
}
