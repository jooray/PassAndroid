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
import org.ligi.passandroid.ext.startActivityFromClass
import org.ligi.passandroid.R
import org.ligi.passandroid.functions.moveWithUndoSnackbar
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.PassStoreProjection
import org.ligi.passandroid.model.PassTemporalGrouping
import org.ligi.passandroid.model.Settings
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.pass_view_holder.CondensedPassViewHolder
import org.ligi.passandroid.ui.pass_view_holder.PassViewHolder
import org.ligi.passandroid.ui.pass_view_holder.VerbosePassViewHolder

class PassAdapter(
        private val passListActivity: AppCompatActivity,
        private val passStoreProjection: PassStoreProjection,
        private val topic: String = ""
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), KoinComponent {

    private val passStore: PassStore by inject()
    private val settings: Settings by inject()

    private sealed class Row {
        data class Header(val title: String) : Row()
        data class PassEntry(val pass: Pass, val isExpired: Boolean = false) : Row()
        data class ExpiredToggle(val count: Int, val expanded: Boolean) : Row()
    }

    private class HeaderViewHolder(val titleView: TextView) : RecyclerView.ViewHolder(titleView)

    private class ExpiredToggleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view.findViewById(R.id.expired_toggle_label)
        val chevron: TextView = view.findViewById(R.id.expired_toggle_chevron)
    }

    private var showExpired = false
    private var rows: List<Row> = emptyList()

    init {
        rebuildRows()
    }

    fun rebuildRows() {
        val allPasses = passStoreProjection.passList
        val archiveTopic = passListActivity.getString(R.string.topic_archive)
        val trashTopic = passListActivity.getString(R.string.topic_trash)
        val isArchiveOrTrash = topic.equals(archiveTopic, ignoreCase = true) ||
            topic.equals(trashTopic, ignoreCase = true)

        if (isArchiveOrTrash) {
            rows = allPasses.map { Row.PassEntry(it, isExpired = false) }
            return
        }

        val grouped = PassTemporalGrouping.group(allPasses)
        val built = mutableListOf<Row>()

        grouped.active.forEach { built.add(Row.PassEntry(it, isExpired = false)) }

        if (grouped.upcoming.isNotEmpty()) {
            built.add(Row.Header(passListActivity.getString(R.string.section_upcoming)))
            grouped.upcoming.forEach { built.add(Row.PassEntry(it, isExpired = false)) }
        }

        if (grouped.expired.isNotEmpty()) {
            built.add(Row.ExpiredToggle(grouped.expired.size, showExpired))
            if (showExpired) {
                grouped.expired.forEach { built.add(Row.PassEntry(it, isExpired = true)) }
            }
        }

        rows = built
    }

    fun getPassAt(position: Int): Pass? = (rows.getOrNull(position) as? Row.PassEntry)?.pass

    fun isPassAt(position: Int): Boolean = rows.getOrNull(position) is Row.PassEntry

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is Row.PassEntry -> VIEW_TYPE_PASS
        is Row.Header -> VIEW_TYPE_HEADER
        is Row.ExpiredToggle -> VIEW_TYPE_EXPIRED_TOGGLE
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(viewGroup.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val view = inflater.inflate(R.layout.pass_list_section_header, viewGroup, false) as TextView
                HeaderViewHolder(view)
            }
            VIEW_TYPE_EXPIRED_TOGGLE -> {
                val view = inflater.inflate(R.layout.pass_list_expired_toggle, viewGroup, false)
                ExpiredToggleViewHolder(view)
            }
            else -> {
                val res = inflater.inflate(R.layout.pass_list_item, viewGroup, false) as CardView
                if (settings.isCondensedModeEnabled()) {
                    CondensedPassViewHolder(res)
                } else {
                    VerbosePassViewHolder(res)
                }
            }
        }
    }

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> {
                (viewHolder as HeaderViewHolder).titleView.text = row.title
            }
            is Row.ExpiredToggle -> {
                val vh = viewHolder as ExpiredToggleViewHolder
                vh.label.text = if (row.expanded) {
                    passListActivity.getString(R.string.section_expired_hide, row.count)
                } else {
                    passListActivity.getString(R.string.section_expired_show, row.count)
                }
                vh.chevron.text = if (row.expanded) "▴" else "▾"
                vh.itemView.setOnClickListener {
                    showExpired = !showExpired
                    rebuildRows()
                    notifyDataSetChanged()
                }
            }
            is Row.PassEntry -> {
                val passHolder = viewHolder as PassViewHolder
                val pass = row.pass
                passHolder.apply(pass, passStore, passListActivity)

                val root = passHolder.view
                root.alpha = if (row.isExpired) 0.72f else 1.0f

                root.setOnClickListener {
                    passStore.currentPass = pass
                    passListActivity.startActivityFromClass(PassViewActivity::class.java)
                }

                root.setOnLongClickListener {
                    showPassActionsSheet(pass, root)
                    true
                }
            }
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
    override fun getItemCount() = rows.size

    companion object {
        private const val VIEW_TYPE_PASS = 0
        private const val VIEW_TYPE_HEADER = 1
        private const val VIEW_TYPE_EXPIRED_TOGGLE = 2
    }

}
