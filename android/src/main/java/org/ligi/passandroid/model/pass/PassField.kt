package org.ligi.passandroid.model.pass

import android.content.res.Resources
import androidx.annotation.StringRes
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class PassField(
    var key: String?,
    var label: String?,
    var value: String?,
    var hide: Boolean,
    var hint: String? = null,
    var dateStyle: String? = null,
    var timeStyle: String? = null,
    var ignoresTimeZone: Boolean = false,
    var numberStyle: String? = null,
    var currencyCode: String? = null
) {

    /** The value as it should be shown (dates and numbers formatted), not as stored. */
    val displayValue: String?
        get() = PassFieldFormatter.format(this)

    fun toHtmlSnippet(): String {
        val result = StringBuilder()

        label?.let { result.append("<b>$label</b> ") }
        displayValue?.let { result.append(it) }

        if (label != null || value != null) {
            result.append("<br/>")
        }
        return "$result"
    }

    companion object {
        fun create(@StringRes label: Int, @StringRes value: Int, res: Resources, hide: Boolean = false, hint: String? = null) = PassField(null, res.getString(label), res.getString(value), hide, hint)
    }
}