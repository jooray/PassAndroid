package org.ligi.passandroid.ui

import android.annotation.SuppressLint
import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager.widget.ViewPager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.ligi.passandroid.ext.startActivityFromClass
import org.ligi.passandroid.ext.startActivityFromURL
import org.ligi.passandroid.R
import org.ligi.passandroid.databinding.PassListBinding
import org.ligi.passandroid.functions.CameraPhoto
import org.ligi.passandroid.functions.WalletBackup
import org.ligi.passandroid.functions.createAndAddEmptyPass
import org.ligi.passandroid.model.PassStoreProjection
import org.ligi.passandroid.model.State
import org.ligi.passandroid.scan.PassScanActivity
import org.ligi.passandroid.ext.permissionRequest

private const val OPEN_FILE_READ_REQUEST_CODE = 1000
private const val BACKUP_CREATE_REQUEST_CODE = 1001
private const val RESTORE_OPEN_REQUEST_CODE = 1002

class PassListActivity : PassAndroidActivity() {

    private lateinit var binding: PassListBinding
    private val drawerToggle by lazy {
        ActionBarDrawerToggle(this, binding.drawerLayout, R.string.drawer_open, R.string.drawer_close)
    }

    private val storagePermission = permissionRequest(Manifest.permission.READ_EXTERNAL_STORAGE)

    private val adapter by lazy { PassTopicFragmentPagerAdapter(passStore.classifier, supportFragmentManager) }

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val photo = if (taken) CameraPhoto.taken(this) else null
        if (photo != null) {
            startActivity(Intent(this, PassImportActivity::class.java).setData(photo))
        } else {
            CameraPhoto.delete(this)
        }
    }

    private fun onTakePhotoClick() {
        try {
            takePhoto.launch(CameraPhoto.prepare(this))
        } catch (e: ActivityNotFoundException) {
            Snackbar.make(binding.fabAddPass, R.string.no_camera_app_found, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun showDeniedFor() {
        Snackbar.make(binding.fabAddPass, R.string.error_no_permission_msg, Snackbar.LENGTH_LONG).show()
    }

    fun scan() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ no longer grants READ_EXTERNAL_STORAGE; use SAF document picker instead
            onAddOpenFileClick()
        } else {
            storagePermission.request(onDenied = ::showDeniedFor) {
                startActivity(Intent(this, PassScanActivity::class.java))
            }
        }
    }

    internal fun onAddOpenFileClick() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            @Suppress("DEPRECATION")
            startActivityForResult(intent, OPEN_FILE_READ_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Snackbar.make(binding.fabAddPass, "Unavailable", Snackbar.LENGTH_LONG).show()
        }
    }

    private fun startBackupPicker() {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        try {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/zip"
                putExtra(Intent.EXTRA_TITLE, "passandroid-nu-backup.zip")
            }
            @Suppress("DEPRECATION")
            startActivityForResult(intent, BACKUP_CREATE_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Snackbar.make(binding.fabAddPass, R.string.backup_failed, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun startRestorePicker() {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/zip"
            }
            @Suppress("DEPRECATION")
            startActivityForResult(intent, RESTORE_OPEN_REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Snackbar.make(binding.fabAddPass, R.string.restore_failed, Snackbar.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    public override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, resultData)
        if (resultCode != Activity.RESULT_OK) return
        val uri = resultData?.data ?: return

        when (requestCode) {
            OPEN_FILE_READ_REQUEST_CODE -> {
                val targetIntent = Intent(this, PassImportActivity::class.java).apply {
                    data = uri
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(targetIntent)
            }
            BACKUP_CREATE_REQUEST_CODE -> {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val count = WalletBackup.exportToUri(this@PassListActivity, uri, settings)
                        withContext(Dispatchers.Main) {
                            Snackbar.make(binding.fabAddPass, getString(R.string.backup_success, count), Snackbar.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Snackbar.make(binding.fabAddPass, R.string.backup_failed, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
            RESTORE_OPEN_REQUEST_CODE -> {
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val count = WalletBackup.importFromUri(
                            this@PassListActivity,
                            uri,
                            settings,
                            passStore,
                            getString(R.string.topic_new)
                        )
                        withContext(Dispatchers.Main) {
                            refresh()
                            Snackbar.make(binding.fabAddPass, getString(R.string.restore_success, count), Snackbar.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Snackbar.make(binding.fabAddPass, R.string.restore_failed, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = PassListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.drawerLayout.addDrawerListener(drawerToggle)
        binding.navigationView.onBackupRequested = { startBackupPicker() }
        binding.navigationView.onRestoreRequested = { startRestorePicker() }

        binding.viewPager.adapter = adapter

        if (adapter.count > 0) {
            binding.viewPager.currentItem = State.lastSelectedTab.coerceIn(0, adapter.count - 1)
        }

        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

            override fun onPageSelected(position: Int) {
                State.lastSelectedTab = position
                invalidateOptionsMenu()
            }

            override fun onPageScrollStateChanged(state: Int) {}
        })

        passStore.syncPassStoreWithClassifier(getString(R.string.topic_new))
        refresh()

        binding.fabAddPass.setOnClickListener {
            showAddPassBottomSheet()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        lifecycleScope.launch {
            passStore.updateChannel.collect {
                binding.navigationView.passStoreUpdate()
                refresh()
            }
        }
    }

    // creating the empty pass writes a tiny icon PNG (Bitmap.compress is @WorkerThread), fine on the UI thread
    @SuppressLint("ThreadConstraint")
    private fun showAddPassBottomSheet() {
        val sheetDialog = BottomSheetDialog(this)
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_add_pass, null)
        sheetDialog.setContentView(sheetView)

        sheetView.findViewById<View>(R.id.sheet_action_open_file).setOnClickListener {
            sheetDialog.dismiss()
            onAddOpenFileClick()
        }

        sheetView.findViewById<View>(R.id.sheet_action_take_photo).setOnClickListener {
            sheetDialog.dismiss()
            onTakePhotoClick()
        }

        sheetView.findViewById<View>(R.id.sheet_action_create_pass).setOnClickListener {
            sheetDialog.dismiss()
            val selectedPos = binding.tabLayout.selectedTabPosition
            val newTitle = if (selectedPos < 0 || selectedPos >= adapter.count) {
                getString(R.string.topic_new)
            } else {
                adapter.getRawTopic(selectedPos)
            }

            val pass = createAndAddEmptyPass(passStore, resources)
            startActivityFromClass(PassEditActivity::class.java)
            passStore.classifier.moveToTopic(pass, newTitle)
        }

        sheetView.findViewById<View>(R.id.sheet_action_scan).setOnClickListener {
            sheetDialog.dismiss()
            scan()
        }

        sheetView.findViewById<View>(R.id.sheet_action_demo_pass).setOnClickListener {
            sheetDialog.dismiss()
            startActivityFromURL("https://espass.it/examples")
        }

        sheetDialog.show()
    }

    fun refresh() {
        adapter.notifyDataSetChanged()
        setupWithViewPagerIfNeeded()
        invalidateOptionsMenu()
        val empty = passStore.classifier.topicByIdMap.isEmpty()
        binding.emptyView.visibility = if (empty) VISIBLE else GONE
        val onlyDefaultTopicExists = passStore.classifier.getTopics().all { it == getString(R.string.topic_new) }
        binding.tabLayout.visibility = if (onlyDefaultTopicExists) GONE else VISIBLE
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.menu_help -> {
            startActivityFromClass(HelpActivity::class.java)
            true
        }

        R.id.menu_emptytrash -> {
            MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.empty_trash_dialog_message))
                .setIcon(R.drawable.ic_alert_warning)
                .setTitle(getString(R.string.empty_trash_dialog_title))
                .setPositiveButton(R.string.emtytrash_label) { _, _ ->
                    val passStoreProjection = PassStoreProjection(
                        passStore,
                        getString(R.string.topic_trash),
                        null
                    )
                    for (pass in passStoreProjection.passList) {
                        passStore.deletePassWithId(pass.id)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
            true
        }
        else -> drawerToggle.onOptionsItemSelected(item) || super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
        refresh()
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val currentIdx = binding.viewPager.currentItem
        val isTrash = adapter.count > 0 && currentIdx in 0 until adapter.count &&
            adapter.getRawTopic(currentIdx) == getString(R.string.topic_trash)
        menu.findItem(R.id.menu_emptytrash)?.isVisible = isTrash
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.activity_pass_list_view, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        drawerToggle.syncState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        drawerToggle.onConfigurationChanged(newConfig)
    }

    private fun setupWithViewPagerIfNeeded() {
        if (!areTabLayoutAndViewPagerInSync()) {
            binding.tabLayout.setupWithViewPager(binding.viewPager)
        }
    }

    private fun areTabLayoutAndViewPagerInSync(): Boolean {
        if (adapter.count != binding.tabLayout.tabCount) {
            return false
        }

        for (i in 0 until adapter.count) {
            val tabAt = binding.tabLayout.getTabAt(i)
            if (tabAt == null || adapter.getPageTitle(i) != tabAt.text) {
                return false
            }
        }
        return true
    }
}
