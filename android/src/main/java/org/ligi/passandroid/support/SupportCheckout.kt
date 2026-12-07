// SPDX-License-Identifier: GPL-3.0-only
package org.ligi.passandroid.support

import android.content.Context
import android.content.res.Configuration
import java.net.URLEncoder
import java.util.Locale

/**
 * PassAndroid-NU: checkout URL builder for the hackyourself.io support framework.
 * Hands off directly to the system browser with lang, theme, and ref — no telemetry,
 * no device IDs, and no in-app network calls.
 */
object SupportCheckout {
    private const val CHECKOUT = "https://hackyourself.io/support/s/passandroid-nu"

    const val REF_MENU = "menu"
    const val REF_HELP = "help"
    const val REF_SETTINGS = "settings"

    private val LANGUAGE = Regex("[a-z]{2}")

    fun url(ref: String, dark: Boolean, language: String?): String {
        val lang = language?.lowercase(Locale.ROOT)?.takeIf { LANGUAGE.matches(it) } ?: "en"
        val theme = if (dark) "dark" else "light"
        return "$CHECKOUT?lang=$lang&theme=$theme&ref=${URLEncoder.encode(ref, "UTF-8")}"
    }

    fun urlForContext(context: Context, ref: String): String {
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = uiMode == Configuration.UI_MODE_NIGHT_YES
        val lang = context.resources.configuration.locales[0]?.language
        return url(ref = ref, dark = isDark, language = lang)
    }
}
