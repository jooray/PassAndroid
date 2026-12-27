package org.ligi.passandroid.ui

import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.view.View
import android.widget.ImageView
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButtonToggleGroup
import org.ligi.passandroid.R
import org.ligi.passandroid.model.PassBitmapDefinitions
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.pass.Pass

/**
 * Lets a pass made from a photo be seen as the photo with a redrawn code, as the code alone or as
 * the untouched photo. Call [show] after the images and the bar code of the page have been set.
 */
class PhotoViewModes(private val passStore: PassStore) {

    /** Id of the selected button. */
    var selected = R.id.photo_mode_with_code

    fun show(root: View, pass: Pass) {
        val group = root.findViewById<MaterialButtonToggleGroup>(R.id.photo_modes)
        val barcode = root.findViewById<View>(R.id.barcode_container)
        val image = root.findViewById<ImageView>(R.id.strip_img_view)

        val photo = (image.drawable as? BitmapDrawable)?.bitmap?.takeIf { image.isVisible }
        val withCode = PhotoWithCodeDrawable.of(pass, photo)

        group.isVisible = withCode != null
        barcode.isVisible = pass.barCode != null
        group.clearOnButtonCheckedListeners()
        if (photo == null || withCode == null) return

        fun apply() {
            val name = if (selected == R.id.photo_mode_original) PassBitmapDefinitions.BITMAP_STRIP else TouchImageActivity.PHOTO_WITH_CODE
            image.isVisible = selected != R.id.photo_mode_code
            barcode.isVisible = selected == R.id.photo_mode_code
            if (selected == R.id.photo_mode_original) image.setImageBitmap(photo) else image.setImageDrawable(withCode)
            image.setOnClickListener {
                passStore.currentPass = pass
                it.context.startActivity(Intent(it.context, TouchImageActivity::class.java).putExtra("IMAGE", name))
            }
        }

        group.check(selected)
        group.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selected = checkedId
                apply()
            }
        }
        apply()
    }
}
