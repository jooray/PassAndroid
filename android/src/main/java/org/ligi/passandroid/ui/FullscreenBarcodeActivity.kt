package org.ligi.passandroid.ui

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import org.ligi.passandroid.ext.lockOrientation
import org.ligi.passandroid.databinding.FullscreenImageBinding
import timber.log.Timber

class FullscreenBarcodeActivity : PassViewActivityBase() {

    private lateinit var binding: FullscreenImageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing || !hasCurrentPass()) {
            return
        }

        binding = FullscreenImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            this.window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    override fun onResume() {
        super.onResume()

        if (isFinishing || !hasCurrentPass()) {
            return
        }

        // Always maximize screen brightness on fullscreen barcode for reliable scanning
        setToFullBrightness()

        val barCode = currentPass.barCode
        if (barCode == null) {
            Timber.w("FullscreenBarcodeActivity in bad state")
            finish()
            return
        }
        setBestFittingOrientationForBarCode(barCode.format?.isQuadratic() ?: true)

        binding.fullscreenBarcode.setImageDrawable(barCode.getBitmap(resources))

        if (barCode.alternativeText != null) {
            binding.alternativeBarcodeText.visibility = View.VISIBLE
            binding.alternativeBarcodeText.text = barCode.alternativeText
        } else {
            binding.alternativeBarcodeText.visibility = View.GONE
        }
    }

    private fun setBestFittingOrientationForBarCode(isQuadratic: Boolean) {
        if (isQuadratic) {
            when (requestedOrientation) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT,
                ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT -> return
                else -> lockOrientation(Configuration.ORIENTATION_PORTRAIT)
            }
        } else {
            when (requestedOrientation) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE -> return
                else -> lockOrientation(Configuration.ORIENTATION_LANDSCAPE)
            }
        }
    }
}
