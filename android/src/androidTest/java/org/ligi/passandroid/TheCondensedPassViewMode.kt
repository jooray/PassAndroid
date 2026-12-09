package org.ligi.passandroid

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.hamcrest.CoreMatchers.containsString
import org.junit.Rule
import org.junit.Test
import org.ligi.passandroid.model.pass.PassField
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.PassListActivity
import org.ligi.passandroid.testutil.TruleskActivityRule
import java.time.ZoneId
import java.time.ZonedDateTime

class TheCondensedPassViewMode {

    @get:Rule
    var rule = TruleskActivityRule(PassListActivity::class.java, false) {
        TestApp.populatePassStoreWithSinglePass()
        val currentPass = TestApp.passStore.currentPass as PassImpl
        currentPass.calendarTimespan = PassImpl.TimeSpan(ZonedDateTime.now().plusMonths(1).withDayOfMonth(23).withHour(20).withMinute(42))
        currentPass.fields = mutableListOf(PassField("textprobe", "bar", "yo", false))
    }

    @Test
    fun testDateShowsForCondensedOff() {
        TestApp.settings.condensedMode = false

        rule.launchActivity()

        onView(withId(R.id.date)).check(matches(withText(containsString("23"))))
        onView(withId(R.id.timeButton)).check(matches(withText(R.string.pass_to_calendar)))

        rule.screenShot("condensed_off")
    }


    @Test
    fun testFieldShowsForCondensedOn() {

        TestApp.settings.condensedMode = true

        rule.launchActivity()

        onView(withId(R.id.date)).check(matches(withText(containsString("bar"))))
        onView(withId(R.id.timeButton)).check(matches(withText(containsString("23"))))

        rule.screenShot("condensed_on")
    }

}
