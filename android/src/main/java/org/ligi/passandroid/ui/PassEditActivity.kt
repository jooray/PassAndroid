package org.ligi.passandroid.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.annotation.IdRes
import androidx.fragment.app.commit
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.ligi.passandroid.ext.doAfterEdit
import org.ligi.passandroid.R
import org.ligi.passandroid.databinding.EditBinding
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.edit.FieldsEditFragment
import org.ligi.passandroid.ui.edit.ImageEditHelper
import org.ligi.passandroid.ui.edit.dialogs.showBarcodeEditDialog
import org.ligi.passandroid.ui.edit.dialogs.showCategoryPickDialog
import org.ligi.passandroid.ui.edit.dialogs.showColorPickDialog
import org.ligi.passandroid.ui.pass_view_holder.EditViewHolder
import org.ligi.passandroid.ext.permissionRequest
import java.util.*

class PassEditActivity : PassAndroidActivity() {

    private lateinit var binding: EditBinding
    private lateinit var currentPass: PassImpl
    private val imageEditHelper by lazy { ImageEditHelper(this, passStore) }

    private val passViewHelper: PassViewHelper by lazy { PassViewHelper(this) }
    private val storagePermission = permissionRequest(Manifest.permission.READ_EXTERNAL_STORAGE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val passFromStore = passStore.currentPass
        if (passFromStore is PassImpl) {
            this.currentPass = passFromStore
        } else {
            finish()
            return
        }

        binding = EditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.categoryView.setOnClickListener {
            MaterialAlertDialogBuilder(this).setItems(R.array.category_edit_options) { _, i ->
                when (i) {
                    0 -> showCategoryPickDialog(this@PassEditActivity, currentPass, refreshCallback)
                    1 -> showColorPickDialog(this@PassEditActivity, currentPass, refreshCallback)
                    2 -> pickWithPermissionCheck(ImageEditHelper.REQ_CODE_PICK_ICON)
                }
            }.show()
        }
        binding.passTitle.doAfterEdit {
            currentPass.description = "$it"
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                add(R.id.container_for_primary_fields, FieldsEditFragment.create(false))
                add(R.id.container_for_secondary_fields, FieldsEditFragment.create(true))
            }
        }

        binding.addBarcodeButton.setOnClickListener {
            showBarcodeEditDialog(
                this@PassEditActivity,
                refreshCallback,
                this@PassEditActivity.currentPass,
                BarCode(PassBarCodeFormat.QR_CODE, UUID.randomUUID().toString().uppercase(Locale.ROOT))
            )
        }
    }

    private fun pickWithPermissionCheck(requestCode: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // System photo/document picker grants temporary URI permission on Android 13+
            imageEditHelper.startPick(requestCode)
        } else {
            storagePermission.request {
                imageEditHelper.startPick(requestCode)
            }
        }
    }

    val refreshCallback = { refresh(currentPass) }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        imageEditHelper.onActivityResult(requestCode, resultCode, data)
    }

    private fun refresh(pass: Pass) {
        val passViewHolder = EditViewHolder(binding.passCard)
        passViewHolder.apply(pass, passStore, this)

        prepareImageUI(R.id.logo_img, R.id.add_logo, ImageEditHelper.REQ_CODE_PICK_LOGO)
        prepareImageUI(R.id.strip_img, R.id.add_strip, ImageEditHelper.REQ_CODE_PICK_STRIP)
        prepareImageUI(R.id.footer_img, R.id.add_footer, ImageEditHelper.REQ_CODE_PICK_FOOTER)

        binding.addBarcodeButton.visibility = if (pass.barCode == null) View.VISIBLE else View.GONE
        val barcodeUIController = BarcodeUIController(window.decorView, pass.barCode, this, passViewHelper)
        barcodeUIController.getBarcodeView().setOnClickListener {
            currentPass.barCode?.let { barcode ->
                showBarcodeEditDialog(this@PassEditActivity, refreshCallback, currentPass, barcode)
            }
        }
    }

    @Pass.PassBitmap
    private fun prepareImageUI(@IdRes logo_img: Int, @IdRes add_logo: Int, requestCode: Int) {
        val imageString = ImageEditHelper.getImageStringByRequestCode(requestCode) ?: return
        val bitmap = currentPass.getBitmap(passStore, imageString)

        val addButton = findViewById<Button>(add_logo) ?: return
        addButton.visibility = if (bitmap == null) View.VISIBLE else View.GONE

        val listener = View.OnClickListener {
            pickWithPermissionCheck(requestCode)
        }

        val logoImage = findViewById<ImageView>(logo_img)
        passViewHelper.setBitmapSafe(logoImage, bitmap)
        logoImage.setOnClickListener(listener)
        addButton.setOnClickListener(listener)
    }

    override fun onResumeFragments() {
        super.onResumeFragments()
        if (::currentPass.isInitialized) {
            refresh(currentPass)
        }
    }

    override fun onPause() {
        if (::currentPass.isInitialized) {
            passStore.save(currentPass)
            passStore.notifyChange()
        }
        super.onPause()
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        android.R.id.home -> {
            finish()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
