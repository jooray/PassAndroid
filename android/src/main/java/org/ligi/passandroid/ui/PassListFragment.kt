package org.ligi.passandroid.ui

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ItemTouchHelper.LEFT
import androidx.recyclerview.widget.ItemTouchHelper.RIGHT
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.ligi.passandroid.R
import org.ligi.passandroid.databinding.PassRecyclerBinding
import org.ligi.passandroid.functions.moveWithUndoSnackbar
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.PassStoreProjection
import org.ligi.passandroid.model.Settings
import kotlin.math.abs

class PassListFragment : Fragment() {

    private lateinit var passStoreProjection: PassStoreProjection
    private lateinit var adapter: PassAdapter

    val passStore: PassStore by inject()
    val settings: Settings by inject()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val inflate = PassRecyclerBinding.inflate(layoutInflater, container, false)

        val topic = arguments?.getString(BUNDLE_KEY_TOPIC) ?: ""
        passStoreProjection = PassStoreProjection(passStore, topic, settings.getSortOrder())
        adapter = PassAdapter(activity as AppCompatActivity, passStoreProjection, topic)

        inflate.passRecyclerview.adapter = adapter
        inflate.passRecyclerview.layoutManager = LinearLayoutManager(activity)

        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val cornerRadius = 16f * density
        val textPadding = 20f * density
        val trashTopic = getString(R.string.topic_trash)

        val bgColorNormal = ContextCompat.getColor(ctx, R.color.nu_primary_container)
        val fgColorNormal = ContextCompat.getColor(ctx, R.color.nu_on_primary_container)
        val fgColorTrash = ContextCompat.getColor(ctx, R.color.nu_error)
        val bgColorTrash = ColorUtils.setAlphaComponent(fgColorTrash, 48)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 15f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bgRect = RectF()

        val simpleItemTouchCallback = object : SimpleCallback(0, LEFT or RIGHT) {
            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: ViewHolder): Int {
                val pos = viewHolder.bindingAdapterPosition
                return if (pos != RecyclerView.NO_POSITION && adapter.isPassAt(pos)) {
                    super.getSwipeDirs(recyclerView, viewHolder)
                } else {
                    0
                }
            }

            override fun onMove(recyclerView: RecyclerView, viewHolder: ViewHolder, target: ViewHolder) = false

            override fun onSwiped(viewHolder: ViewHolder, swipeDir: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    this@PassListFragment.onSwiped(pos, swipeDir)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && abs(dX) > 1f) {
                    val pos = viewHolder.bindingAdapterPosition
                    val pass = adapter.getPassAt(pos)
                    if (pass != null) {
                        val itemView = viewHolder.itemView
                        val offset = if (dX < 0f) -1 else 1
                        val nextTopic = passStore.classifier.getTopicWithOffset(pass, offset)
                        val isTrash = nextTopic != null && nextTopic.equals(trashTopic, ignoreCase = true)

                        val baseLabel = if (nextTopic != null) {
                            getString(R.string.swipe_move_to, nextTopic)
                        } else {
                            getString(R.string.move_to_new_topic)
                        }
                        val label = if (dX > 0f) "→ $baseLabel" else "$baseLabel ←"

                        bgPaint.color = if (isTrash) bgColorTrash else bgColorNormal
                        textPaint.color = if (isTrash) fgColorTrash else fgColorNormal

                        bgRect.set(
                            itemView.left.toFloat(),
                            itemView.top.toFloat(),
                            itemView.right.toFloat(),
                            itemView.bottom.toFloat()
                        )

                        c.save()
                        if (dX > 0f) {
                            c.clipRect(
                                itemView.left.toFloat(),
                                itemView.top.toFloat(),
                                (itemView.left + dX + cornerRadius).coerceAtMost(itemView.right.toFloat()),
                                itemView.bottom.toFloat()
                            )
                        } else {
                            c.clipRect(
                                (itemView.right + dX - cornerRadius).coerceAtLeast(itemView.left.toFloat()),
                                itemView.top.toFloat(),
                                itemView.right.toFloat(),
                                itemView.bottom.toFloat()
                            )
                        }

                        c.drawRoundRect(bgRect, cornerRadius, cornerRadius, bgPaint)

                        val textY = itemView.top + (itemView.height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
                        if (dX > 0f) {
                            textPaint.textAlign = Paint.Align.LEFT
                            c.drawText(label, itemView.left + textPadding, textY, textPaint)
                        } else {
                            textPaint.textAlign = Paint.Align.RIGHT
                            c.drawText(label, itemView.right - textPadding, textY, textPaint)
                        }
                        c.restore()
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        val itemTouchHelper = ItemTouchHelper(simpleItemTouchCallback)
        itemTouchHelper.attachToRecyclerView(inflate.passRecyclerview)

        viewLifecycleOwner.lifecycleScope.launch {
            @Suppress("DEPRECATION")
            val subscription = passStore.updateChannel.openSubscription()
            try {
                for (update in subscription) {
                    passStoreProjection.refresh()
                    adapter.rebuildRows()
                    adapter.notifyDataSetChanged()
                }
            } finally {
                subscription.cancel()
            }
        }
        return inflate.root
    }

    @VisibleForTesting
    fun onSwiped(pos: Int, swipeDir: Int) {
        val pass = adapter.getPassAt(pos) ?: return
        val nextTopic = passStore.classifier.getTopicWithOffset(pass, if (swipeDir == LEFT) -1 else 1)

        activity?.let {
            if (nextTopic != null) {
                moveWithUndoSnackbar(passStore.classifier, pass, nextTopic, it)
            } else {
                MoveToNewTopicUI(it, passStore, pass).show()
            }
        }
    }

    companion object {
        private const val BUNDLE_KEY_TOPIC = "topic"

        fun newInstance(topic: String) = PassListFragment().apply {
            arguments = bundleOf(BUNDLE_KEY_TOPIC to topic)
        }
    }
}
