package org.ligi.passandroid.model.pass

import java.time.DateTimeException
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Turns the raw value of a pkpass field into what Apple Wallet would show, honouring
 * dateStyle / timeStyle / ignoresTimeZone and numberStyle / currencyCode.
 */
object PassFieldFormatter {

    // a full W3C date-time; used for fields stored before the styles were kept
    private val ISO_DATE_TIME = Regex("""^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)?(Z|[+-]\d{2}:?\d{2})$""")

    fun format(field: PassField, locale: Locale = Locale.getDefault(), zone: ZoneId = ZoneId.systemDefault()): String? {
        val value = field.value ?: return null
        return formatDate(field, value, locale, zone)
            ?: formatNumber(field, value, locale)
            ?: value
    }

    private fun toFormatStyle(pkStyle: String?): FormatStyle? = when (pkStyle) {
        "PKDateStyleShort" -> FormatStyle.SHORT
        "PKDateStyleMedium" -> FormatStyle.MEDIUM
        "PKDateStyleLong" -> FormatStyle.LONG
        "PKDateStyleFull" -> FormatStyle.FULL
        else -> null
    }

    private fun formatDate(field: PassField, value: String, locale: Locale, zone: ZoneId): String? {
        val hasStyle = field.dateStyle != null || field.timeStyle != null
        val trimmed = value.trim()
        if (!hasStyle && !ISO_DATE_TIME.matches(trimmed)) return null

        val parsed = try {
            ZonedDateTime.parse(trimmed)
        } catch (e: DateTimeException) {
            return null
        }

        val dateStyle: FormatStyle?
        val timeStyle: FormatStyle?
        val keepOriginalZone: Boolean
        if (hasStyle) {
            dateStyle = toFormatStyle(field.dateStyle)
            timeStyle = toFormatStyle(field.timeStyle)
            keepOriginalZone = field.ignoresTimeZone
        } else {
            // legacy field without styles: show the wall-clock time the pass was written with
            dateStyle = FormatStyle.MEDIUM
            timeStyle = FormatStyle.SHORT
            keepOriginalZone = true
        }

        // Apple shows the raw value when both styles are PKDateStyleNone
        if (dateStyle == null && timeStyle == null) return null

        val dateTime = if (keepOriginalZone) parsed else parsed.withZoneSameInstant(zone)

        val formatter = when {
            dateStyle != null && timeStyle != null -> DateTimeFormatter.ofLocalizedDateTime(dateStyle, timeStyle)
            dateStyle != null -> DateTimeFormatter.ofLocalizedDate(dateStyle)
            else -> DateTimeFormatter.ofLocalizedTime(timeStyle)
        }.withLocale(locale)

        return try {
            dateTime.format(formatter)
        } catch (e: DateTimeException) {
            null
        }
    }

    private fun formatNumber(field: PassField, value: String, locale: Locale): String? {
        val currencyCode = field.currencyCode
        val numberStyle = field.numberStyle
        if (currencyCode == null && numberStyle == null) return null

        val number = value.trim().toBigDecimalOrNull() ?: return null

        val format = if (currencyCode != null) {
            NumberFormat.getCurrencyInstance(locale).apply {
                try {
                    currency = Currency.getInstance(currencyCode)
                    maximumFractionDigits = currency!!.defaultFractionDigits.coerceAtLeast(0)
                    minimumFractionDigits = maximumFractionDigits
                } catch (e: IllegalArgumentException) {
                    return null
                }
            }
        } else when (numberStyle) {
            "PKNumberStyleDecimal" -> NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 10 }
            "PKNumberStylePercent" -> NumberFormat.getPercentInstance(locale).apply { maximumFractionDigits = 10 }
            "PKNumberStyleScientific" -> return number.toString()
            "PKNumberStyleSpellOut" -> return null
            else -> return null
        }

        return format.format(number as BigDecimal)
    }
}
