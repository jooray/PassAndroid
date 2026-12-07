package org.ligi.passandroid.ui

import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.ligi.kaxt.startActivityFromClass
import org.ligi.passandroid.R
import org.ligi.passandroid.functions.moveWithUndoSnackbar
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.PassStoreProjection
import org.ligi.passandroid.model.Settings
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.pass_view_holder.CondensedPassViewHolder
import org.ligi.passandroid.ui.pass_view_holder.PassViewHolder
import org.ligi.passandroid.ui.pass_view_holder.VerbosePassViewHolder

class PassAdapter(
        private val passListActivity: AppCompatActivity,
        private val passStoreProjection: PassStoreProjection
) : RecyclerView.Adapter<PassViewHolder>(), KoinComponent {

    private val passStore: PassStore by inject ()
    private val settings: Settings by inject ()

    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): PassViewHolder {
        val inflater = LayoutInflater.from(viewGroup.context)

        val res = inflater.inflate(R.layout.pass_list_item, viewGroup, false) as CardView
        return if (settings.isCondensedModeEnabled()) {
            CondensedPassViewHolder(res)
        } else {
            VerbosePassViewHolder(res)
        }
    }

    override fun onBindViewHolder(viewHolder: PassViewHolder, position: Int) {
        val pass = passStoreProjection.passList[position]

        viewHolder.apply(pass, passStore, passListActivity)

        val root = viewHolder.view

        root.setOnClickListener {
            passStore.currentPass = pass
            passListActivity.startActivityFromClass(PassViewActivity::class.java)
        }

        root.setOnLongClickListener {
            showPassActionsSheet(pass, root)
            true
        }
    }

    private fun showPassActionsSheet(pass: Pass, anchorView: View) {
        val dialog = BottomSheetDialog(passListActivity)
        val sheetView = passListActivity.layoutInflater.inflate(R.layout.bottom_sheet_pass_actions, null)
        dialog.setContentView(sheetView)

        val titleView = sheetView.findViewById<TextView>(R.id.sheet_pass_title)
        titleView.text = pass.description?.takeIf { it.isNotBlank() } ?: passListActivity.getString(R.string.app_name)

        val archiveTopic = passListActivity.getString(R.string.topic_archive)
        val newTopic = passListActivity.getString(R.string.topic_new)
        val currentTopic = passStore.classifier.getTopic(pass, "")
        val isArchived = currentTopic == archiveTopic

        val archiveLabel = sheetView.findViewById<TextView>(R.id.sheet_action_archive_label)
        archiveLabel.text = if (isArchived) {
            passListActivity.getString(R.string.swipe_move_to, newTopic)
        } else {
            passListActivity.getString(R.string.pass_action_archive)
        }

        sheetView.findViewById<View>(R.id.sheet_action_rename).setOnClickListener {
            dialog.dismiss()
            showRenameDialog(pass, anchorView)
        }

        sheetView.findViewById<View>(R.id.sheet_action_edit).setOnClickListener {
            dialog.dismiss()
            passStore.currentPass = pass
            passListActivity.startActivityFromClass(PassEditActivity::class.java)
        }

        sheetView.findViewById<View>(R.id.sheet_action_archive).setOnClickListener {
            dialog.dismiss()
            val targetTopic = if (isArchived) newTopic else archiveTopic
            moveWithUndoSnackbar(passStore.classifier, pass, targetTopic, passListActivity)
        }

        sheetView.findViewById<View>(R.id.sheet_action_move_topic).setOnClickListener {
            dialog.dismiss()
            MoveToNewTopicUI(passListActivity, passStore, pass).show()
        }

        sheetView.findViewById<View>(R.id.sheet_action_share).setOnClickListener {
            dialog.dismiss()
            PassExportTaskAndShare(passListActivity, passStore.getPathForID(pass.id)).execute()
        }

        sheetView.findViewById<View>(R.id.sheet_action_delete).setOnClickListener {
            dialog.dismiss()
            MaterialAlertDialogBuilder(passListActivity)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_confirm_text)
                .setPositiveButton(R.string.delete) { _, _ ->
                    passStore.deletePassWithId(pass.id)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        dialog.show()
    }

    private fun showRenameDialog(pass: Pass, anchorView: View) {
        val density = passListActivity.resources.displayMetrics.density
        val padH = (24 * density).toInt()
        val padTop = (12 * density).toInt()

        val input = EditText(passListActivity).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = passListActivity.getString(R.string.rename_pass_hint)
            setText(pass.description.orEmpty())
            setSelection(text.length)
        }
        val container = FrameLayout(passListActivity).apply {
            setPadding(padH, padTop, padH, 0)
            addView(input)
        }

        MaterialAlertDialogBuilder(passListActivity)
            .setTitle(R.string.pass_action_rename)
            .setView(container)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val newTitle = input.text.toString().trim()
                if (newTitle.isNotEmpty() && pass is PassImpl) {
                    pass.description = newTitle
                    passStore.save(pass)
                    passStore.notifyChange()
                    Snackbar.make(anchorView, R.string.pass_renamed, Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun getItemId(position: Int) = position.toLong()
    private val list = passStoreProjection.passList
    override fun getItemCount() = list.size

}
