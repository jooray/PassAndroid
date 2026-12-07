package org.ligi.passandroid.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatActivity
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
import org.ligi.passandroid.databinding.PassRecyclerBinding
import org.ligi.passandroid.functions.moveWithUndoSnackbar
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.PassStoreProjection
import org.ligi.passandroid.model.Settings

class PassListFragment : Fragment() {

    private lateinit var passStoreProjection: PassStoreProjection
    private lateinit var adapter: PassAdapter

    val passStore: PassStore by inject()
    val settings: Settings by inject()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val inflate = PassRecyclerBinding.inflate(layoutInflater, container, false)

        val topic = arguments?.getString(BUNDLE_KEY_TOPIC) ?: ""
        passStoreProjection = PassStoreProjection(passStore, topic, settings.getSortOrder())
        adapter = PassAdapter(activity as AppCompatActivity, passStoreProjection)

        inflate.passRecyclerview.adapter = adapter
        inflate.passRecyclerview.layoutManager = LinearLayoutManager(activity)

        val simpleItemTouchCallback = object : SimpleCallback(0, LEFT or RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: ViewHolder, target: ViewHolder) = false

            override fun onSwiped(viewHolder: ViewHolder, swipeDir: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    this@PassListFragment.onSwiped(pos, swipeDir)
                }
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
        if (pos !in passStoreProjection.passList.indices) return
        val pass = passStoreProjection.passList[pos]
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
