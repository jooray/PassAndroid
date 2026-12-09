package org.ligi.passandroid.ui.edit.dialogs

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.ligi.passandroid.R
import org.ligi.passandroid.databinding.EditColorBinding
import org.ligi.passandroid.model.pass.Pass

private val PRESETS = intArrayOf(
    0xFF000000.toInt(), 0xFF424242.toInt(), 0xFFFFFFFF.toInt(), 0xFFB71C1C.toInt(), 0xFFE53935.toInt(), 0xFFF4511E.toInt(),
    0xFFFFB300.toInt(), 0xFF7CB342.toInt(), 0xFF2E7D32.toInt(), 0xFF00897B.toInt(), 0xFF039BE5.toInt(), 0xFF1E3A8A.toInt(),
)

fun showColorPickDialog(context: Context, pass: Pass, refreshCallback: () -> Unit) {
    val binding = EditColorBinding.inflate(LayoutInflater.from(context))
    val density = context.resources.displayMetrics.density
    val hsv = FloatArray(3)
    var color = pass.accentColor or 0xFF000000.toInt()
    var updating = false

    fun swatch(fill: Int, radius: Float) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius
        setStroke((1 * density).toInt(), 0x33000000)
    }

    fun show(newColor: Int, fromHex: Boolean = false) {
        updating = true
        color = newColor or 0xFF000000.toInt()
        Color.colorToHSV(color, hsv)
        binding.colorPreview.background = swatch(color, 12 * density)
        binding.hue.value = hsv[0].coerceIn(0f, 360f)
        binding.saturation.value = hsv[1].coerceIn(0f, 1f)
        binding.brightness.value = hsv[2].coerceIn(0f, 1f)
        if (!fromHex) binding.hex.setText(String.format("#%06X", color and 0xFFFFFF))
        updating = false
    }

    val size = (40 * density).toInt()
    val margin = (4 * density).toInt()
    PRESETS.forEach { preset ->
        binding.presets.addView(View(context).apply {
            background = swatch(preset, size / 2f)
            contentDescription = String.format("#%06X", preset and 0xFFFFFF)
            setOnClickListener { show(preset) }
        }, GridLayout.LayoutParams().apply {
            width = size
            height = size
            setMargins(margin, margin, margin, margin)
        })
    }

    val fromSliders = { _: Any, _: Float, fromUser: Boolean ->
        if (fromUser && !updating) {
            show(Color.HSVToColor(floatArrayOf(binding.hue.value, binding.saturation.value, binding.brightness.value)))
        }
    }
    binding.hue.addOnChangeListener(fromSliders)
    binding.saturation.addOnChangeListener(fromSliders)
    binding.brightness.addOnChangeListener(fromSliders)

    binding.hex.doAfterTextChanged { text ->
        if (updating) return@doAfterTextChanged
        val hex = text?.toString()?.removePrefix("#") ?: return@doAfterTextChanged
        if (hex.length == 6) hex.toIntOrNull(16)?.let { show(it, fromHex = true) }
    }

    show(color)

    MaterialAlertDialogBuilder(context)
        .setTitle(R.string.change_color_dialog_title)
        .setView(binding.root)
        .setPositiveButton(android.R.string.ok) { _, _ ->
            pass.accentColor = color
            refreshCallback.invoke()
        }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
}
