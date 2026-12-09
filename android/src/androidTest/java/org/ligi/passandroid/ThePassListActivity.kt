package org.ligi.passandroid

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import org.junit.Rule
import org.junit.Test
import org.ligi.passandroid.R.id.pass_recyclerview
import org.ligi.passandroid.functions.checkThatHelpIsThere
import org.ligi.passandroid.ui.PassListActivity
import org.ligi.passandroid.testutil.TruleskActivityRule

class ThePassListActivity {

    @get:Rule
    var rule = TruleskActivityRule(PassListActivity::class.java) {
        TestApp.populatePassStoreWithSinglePass()
    }

    @Test
    fun testListIsThere() {

        onView(withId(pass_recyclerview)).check(matches(isDisplayed()))
        rule.screenShot("list")
    }

    @Test
    fun testHelpMenuBringsUsToHelp() {
        onView(withId(R.id.menu_help)).perform(click())

        checkThatHelpIsThere()
    }

    @Test
    fun testAddSheetOffersOpenFile() {
        onView(withId(R.id.fab_add_pass)).perform(click())

        onView(withId(R.id.sheet_action_open_file)).check(matches(isDisplayed()))
        rule.screenShot("add_sheet")

        pressBack()
        onView(withId(R.id.fab_add_pass)).check(matches(isDisplayed()))
    }

}
