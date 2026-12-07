package org.ligi.passandroid.ui

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.annotation.UiThread
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.ligi.passandroid.R
import org.ligi.passandroid.Tracker
import java.io.File

internal open class PassExportTaskAndShare(
    protected val activity: Activity,
    private val inputPath: File
) : KoinComponent {

    val tracker: Tracker by inject()

    @UiThread
    fun execute() {
        val file = File(activity.filesDir, "share/share.espass") // important - the FileProvider must be configured for this path
        val passExporter = PassExporter(inputPath, file)
        val progressDialog = MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.preparing_pass)
            .setMessage(R.string.please_wait)
            .setCancelable(false)
            .show()

        val handler = Handler(Looper.getMainLooper())
        Thread {
            passExporter.export()
            handler.post {
                if (!activity.isFinishing && !activity.isDestroyed && progressDialog.isShowing) {
                    progressDialog.dismiss()
                }

                if (passExporter.exception != null) {
                    tracker.trackException("passExporterException", passExporter.exception!!, false)
                    Toast.makeText(activity, "could not export pass: " + passExporter.exception, Toast.LENGTH_LONG).show()
                } else {
                    val uriForFile = FileProvider.getUriForFile(activity, activity.getString(R.string.authority_fileprovider), file)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_SUBJECT, activity.getString(R.string.passbook_is_shared_subject))
                        putExtra(Intent.EXTRA_STREAM, uriForFile)
                        type = "application/vnd.espass-espass"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    activity.startActivity(Intent.createChooser(shareIntent, activity.getString(R.string.passbook_share_chooser_title)))
                }
            }
        }.start()
    }
}
