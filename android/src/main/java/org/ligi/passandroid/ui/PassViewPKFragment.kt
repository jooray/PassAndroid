package org.ligi.passandroid.ui

import android.content.Intent
import android.os.Bundle
import android.text.util.Linkify
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.text.parseAsHtml
import androidx.core.text.util.LinkifyCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import org.koin.android.ext.android.inject
import org.ligi.kaxt.startActivityFromClass
import org.ligi.passandroid.R
import org.ligi.passandroid.maps.PassbookMapsFacade
import org.ligi.passandroid.model.PassBitmapDefinitions
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.ui.pass_view_holder.VerbosePassViewHolder

class PassViewPKFragment : Fragment() {

    private val passViewHelper by lazy { PassViewHelper(requireActivity()) }
    internal val passStore: PassStore by inject()
    lateinit var pass: Pass

    private fun processImage(view: ImageView, name: String, pass: Pass) {
        val bitmap = pass.getBitmap(passStore, name)
        if (bitmap != null && bitmap.width > 300) {
            view.setOnClickListener {
                val intent = Intent(view.context, TouchImageActivity::class.java)
                intent.putExtra("IMAGE", name)
                startActivity(intent)
            }
        }
        passViewHelper.setBitmapSafe(view, bitmap)
    }

    override fun onResume() {
        super.onResume()
        if (!::pass.isInitialized) return
        val root = requireView()

        val backFields = root.findViewById<TextView>(R.id.back_fields)
        val moreTextView = root.findViewById<TextView>(R.id.moreTextView)

        moreTextView.setOnClickListener {
            if (backFields.visibility == View.VISIBLE) {
                backFields.visibility = View.GONE
                moreTextView.setText(R.string.more)
            } else {
                backFields.visibility = View.VISIBLE
                moreTextView.setText(R.string.less)
            }
        }

        val fieldMap: Map<String, ViewGroup> = mapOf(
            "primaryFields" to root.findViewById(R.id.primary_field_container),
            "auxiliaryFields" to root.findViewById(R.id.auxiliary_field_container),
            "headerFields" to root.findViewById(R.id.header_field_container),
            "secondaryFields" to root.findViewById(R.id.secondary_field_container)
        )

        val fieldCount = mutableMapOf<String, Int>()
        fieldMap.keys.forEach { fieldCount[it] = 0 }

        root.findViewById<View>(R.id.barcode_img).setOnClickListener {
            passStore.currentPass = pass
            activity?.startActivityFromClass(FullscreenBarcodeActivity::class.java)
        }

        BarcodeUIController(root, pass.barCode, requireActivity(), passViewHelper)

        processImage(root.findViewById(R.id.logo_img_view), PassBitmapDefinitions.BITMAP_LOGO, pass)
        processImage(root.findViewById(R.id.footer_img_view), PassBitmapDefinitions.BITMAP_FOOTER, pass)
        processImage(root.findViewById(R.id.thumbnail_img_view), PassBitmapDefinitions.BITMAP_THUMBNAIL, pass)
        processImage(root.findViewById(R.id.strip_img_view), PassBitmapDefinitions.BITMAP_STRIP, pass)

        val mapContainer = root.findViewById<View>(R.id.map_container)
        if (mapContainer != null) {
            if (!(pass.locations.isNotEmpty() && PassbookMapsFacade.init(activity as FragmentActivity))) {
                @Suppress("PLUGIN_WARNING")
                mapContainer.visibility = View.GONE
            }
        }

        val backStrBuilder = StringBuilder()
        fieldMap.values.forEach { it.removeAllViews() }

        for (field in pass.fields) {
            val hint = field.hint
            if (field.hide) {
                backStrBuilder.append(field.toHtmlSnippet())
            } else if (hint != null) {
                val targetContainer = fieldMap[hint] ?: continue
                val count = fieldCount[hint] ?: 0
                val v = requireActivity().layoutInflater.inflate(R.layout.vertical_field_item, targetContainer, false)
                val key = v?.findViewById<TextView>(R.id.key)
                key?.text = field.label
                val value = v?.findViewById<TextView>(R.id.value)
                value?.text = field.value

                if (hint == "primaryFields") {
                    value?.textSize = 40f
                    key?.textSize = 20f
                    val params = RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT
                    )
                    if (count == 0) {
                        params.addRule(RelativeLayout.ALIGN_PARENT_LEFT)
                        value?.gravity = Gravity.START
                        key?.gravity = Gravity.START
                        v?.layoutParams = params
                    } else {
                        params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT)
                        value?.gravity = Gravity.END
                        key?.gravity = Gravity.END
                        v?.layoutParams = params
                    }
                }
                targetContainer.addView(v)
                key?.let { LinkifyCompat.addLinks(it, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES) }
                value?.let { LinkifyCompat.addLinks(it, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES) }
                fieldCount[hint] = count + 1
            }
        }

        if (backStrBuilder.isNotEmpty()) {
            backFields.text = "$backStrBuilder".parseAsHtml()
            moreTextView.visibility = View.VISIBLE
        } else {
            moreTextView.visibility = View.GONE
        }

        LinkifyCompat.addLinks(backFields, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES)

        val passViewHolder = VerbosePassViewHolder(root.findViewById(R.id.pass_card))
        passViewHolder.apply(pass, passStore, requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.activity_pass_view_page, container, false)
        val uuid = arguments?.getString(PassViewActivityBase.EXTRA_KEY_UUID)
        val resolved = if (uuid != null) {
            passStore.getPassbookForId(uuid) ?: passStore.currentPass
        } else {
            passStore.currentPass
        }
        if (resolved != null) {
            pass = resolved
        }
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val passExtrasContainer = view.findViewById<LinearLayout>(R.id.passExtrasContainer)
        val passExtrasView = layoutInflater.inflate(R.layout.pkpass_view_extra_data, passExtrasContainer, false)
        passExtrasContainer.addView(passExtrasView)
    }
}
