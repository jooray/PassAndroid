package org.ligi.passandroid

import androidx.recyclerview.widget.ItemTouchHelper
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.matcher.RootMatchers.isDialog
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.ligi.passandroid.ui.PassListActivity
import org.ligi.passandroid.ui.PassListFragment
import org.ligi.passandroid.testutil.TruleskIntentRule

const val CUSTOM_PROBE = "FOO_PROBE"

class ThePassListSwiping {

    @get:Rule
    val rule = TruleskIntentRule(PassListActivity::class.java) {
        TestApp.populatePassStoreWithSinglePass()
    }

    @Test
    fun testWeCanMoveToTrash() {
        fakeSwipeLeft()

        onView(withText(R.string.topic_trash)).inRoot(isDialog()).perform(click())

        assertThat(TestApp.passStore.classifier.getTopics()).containsExactly(rule.activity.getString(R.string.topic_trash))
    }


    @Test
    fun testWeCanMoveToArchive() {
        fakeSwipeLeft()

        onView(withText(R.string.topic_archive)).inRoot(isDialog()).perform(click())

        assertThat(TestApp.passStore.classifier.getTopics()).containsExactly(rule.activity.getString(R.string.topic_archive))
    }

    @Test
    fun testWeCanMoveToCustom() {

        fakeSwipeLeft()

        onView(withId(R.id.new_topic_edit)).inRoot(isDialog()).perform(replaceText(CUSTOM_PROBE))

        onView(withText(android.R.string.ok)).inRoot(isDialog()).perform(click())

        assertThat(TestApp.passStore.classifier.getTopics()).containsExactly(CUSTOM_PROBE)
    }


    @Test
    fun testDialogOpensWhenSwipeLeft() {
        fakeSwipeLeft()
        onView(withText(R.string.move_to_new_topic)).inRoot(isDialog()).check(matches(isDisplayed()))
    }

    @Test
    fun testDialogOpensWhenSwipeRight() {

        fakeSwipeRight()

        rule.screenShot("move_to_new_topic_dialog")

        onView(withText(R.string.move_to_new_topic)).inRoot(isDialog()).check(matches(isDisplayed()))
    }

    /*
      we have to fake swiping as the espresso methods swipeLeft and swipeRight made
      these tests flaky - more info here:
      http://stackoverflow.com/questions/35397439/swipe-tests-flaky-on-recyclerview
     */
    private fun fakeSwipe(dir: Int) {
        // wait until the list shows the pass, its rows are built asynchronously
        onView(withText("description")).check(matches(isDisplayed()))
        rule.activity.runOnUiThread {
            val fragment = rule.activity.supportFragmentManager.fragments.firstOrNull { fragment -> fragment is PassListFragment } as PassListFragment
            fragment.onSwiped(fragment.firstPassPosition(), dir)
        }
    }

    private fun fakeSwipeRight() = fakeSwipe(ItemTouchHelper.RIGHT)
    private fun fakeSwipeLeft() = fakeSwipe(ItemTouchHelper.LEFT)

}
