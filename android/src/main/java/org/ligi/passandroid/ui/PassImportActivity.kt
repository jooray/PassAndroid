package org.ligi.passandroid.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View.GONE
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ligi.passandroid.ext.startActivityFromClass
import org.ligi.passandroid.ext.alert
import org.ligi.passandroid.R
import org.ligi.passandroid.databinding.ActivityImportBinding
import org.ligi.passandroid.functions.CameraPhoto
import org.ligi.passandroid.functions.fromURI
import org.ligi.passandroid.ext.permissionRequest

class PassImportActivity : PassAndroidActivity() {

    private lateinit var binding: ActivityImportBinding
    private val storagePermission = permissionRequest(Manifest.permission.READ_EXTERNAL_STORAGE)

    private fun resolveImportUri(): Uri? {
        intent?.data?.let { return it }
        if (intent?.action == Intent.ACTION_SEND) {
            return IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        }
        return null
    }

    private fun doImportWithPermissionCheck(withPermission: Boolean) {
        if (!withPermission || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            doImport(false)
        } else {
            storagePermission.request(onDenied = ::onExternalStorageDenied) {
                doImport(true)
            }
        }
    }

    private fun doImport(withPermission: Boolean) {
        val uri = resolveImportUri()
        if (uri == null) {
            finish()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val fromURI = fromURI(this@PassImportActivity, uri, tracker)

                if (fromURI == null) {
                    withContext(Dispatchers.Main) {
                        if (!isFinishing && !isDestroyed) {
                            binding.progressContainer.visibility = GONE
                            alert(R.string.pass_import_failed, R.string.problem, onOK = { finish() })
                        }
                    }
                    return@launch
                }

                if (isFinishing) {
                    val spec = UnzipPassController.InputStreamUnzipControllerSpec(
                        fromURI,
                        application,
                        passStore,
                        null,
                        null
                    )
                    UnzipPassController.processInputStream(spec)
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    if (isFinishing || isDestroyed) return@withContext
                    binding.progressContainer.visibility = GONE
                    UnzipPassDialog.show(fromURI, this@PassImportActivity, passStore) { path ->
                        val id = path.split("/".toRegex()).dropLastWhile(String::isEmpty).lastOrNull()
                        val passbookForId = id?.let { passStore.getPassbookForId(it) }
                        if (passbookForId != null) {
                            passStore.currentPass = passbookForId
                            passStore.classifier.moveToTopic(passbookForId, getString(R.string.topic_new))
                            startActivityFromClass(PassViewActivity::class.java)
                        }
                        finish()
                    }
                }
            } catch (e: Exception) {
                val isPermissionError = e is SecurityException || e.message?.contains("Permission", ignoreCase = true) == true
                if (isPermissionError && !withPermission && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    withContext(Dispatchers.Main) {
                        if (!isFinishing && !isDestroyed) {
                            doImportWithPermissionCheck(true)
                        }
                    }
                } else {
                    tracker.trackException("Error in import", e, false)
                    withContext(Dispatchers.Main) {
                        if (!isFinishing && !isDestroyed) {
                            binding.progressContainer.visibility = GONE
                            val msgRes = if (isPermissionError) R.string.error_no_permission_msg else R.string.pass_import_failed
                            alert(msgRes, R.string.problem, onOK = { finish() })
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri = resolveImportUri()
        if (uri?.scheme == null) {
            tracker.trackException("invalid_import_uri", false)
            finish()
            return
        }

        binding = ActivityImportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        doImportWithPermissionCheck(false)
    }

    override fun onDestroy() {
        // the pass has its own copy by now
        if (isFinishing && CameraPhoto.isCameraPhoto(this, intent)) CameraPhoto.delete(this)
        super.onDestroy()
    }

    private fun onExternalStorageDenied() {
        binding.progressContainer.visibility = GONE
        alert(R.string.error_no_permission_msg, R.string.error_no_permission_title, onOK = { finish() })
    }
}
