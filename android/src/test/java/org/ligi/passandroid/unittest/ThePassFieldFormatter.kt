package org.ligi.passandroid.unittest

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.ligi.passandroid.model.pass.PassField
import org.ligi.passandroid.model.pass.PassFieldFormatter
import java.time.ZoneId
import java.util.Locale

class ThePassFieldFormatter {

    private val newYork = ZoneId.of("America/New_York")

    // JDK locale data may use (narrow) no-break spaces, e.g. before "AM"
    private fun fmt(field: PassField) =
        PassFieldFormatter.format(field, Locale.US, newYork)!!.replace(Regex("[\\u00A0\\u202F]"), " ")

    private fun field(value: String?, dateStyle: String? = null, timeStyle: String? = null, ignoresTimeZone: Boolean = false) =
        PassField("k", "label", value, false, "primaryFields", dateStyle, timeStyle, ignoresTimeZone)

    @Test
    fun timeOnlyIgnoringTimeZone() {
        // FlixBus: departure 10:10 in Bratislava must read 10:10 whatever the device zone
        val f = field("2026-12-10T10:10:00.000+01:00", "PKDateStyleNone", "PKDateStyleShort", ignoresTimeZone = true)
        assertThat(fmt(f)).isEqualTo("10:10 AM")
    }

    @Test
    fun dateOnly() {
        val f = field("2026-12-10T10:10:00.000+01:00", "PKDateStyleMedium", "PKDateStyleNone", ignoresTimeZone = true)
        assertThat(fmt(f)).isEqualTo("Dec 10, 2026")
    }

    @Test
    fun convertsToDeviceZoneUnlessIgnored() {
        val f = field("2026-12-10T10:10:00+01:00", "PKDateStyleNone", "PKDateStyleShort")
        assertThat(fmt(f)).isEqualTo("4:10 AM")
    }

    @Test
    fun bothNoneKeepsRawValue() {
        val f = field("2026-12-10T10:10:00+01:00", "PKDateStyleNone", "PKDateStyleNone")
        assertThat(fmt(f)).isEqualTo("2026-12-10T10:10:00+01:00")
    }

    @Test
    fun legacyFieldWithoutStylesStillGetsFormatted() {
        val f = field("2026-12-10T10:10:00.000+01:00")
        assertThat(fmt(f)).contains("Dec 10, 2026").contains("10:10 AM")
    }

    @Test
    fun plainTextIsUntouched() {
        assertThat(fmt(field("11C"))).isEqualTo("11C")
        assertThat(fmt(field("not a date", "PKDateStyleShort"))).isEqualTo("not a date")
    }

    @Test
    fun currency() {
        val f = PassField("k", "Balance", "12.5", false, currencyCode = "EUR")
        assertThat(fmt(f)).isEqualTo("€12.50")
    }
}
