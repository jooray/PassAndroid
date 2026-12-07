package org.ligi.passandroid.ui

import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.PagerAdapter
import org.ligi.passandroid.model.PassClassifier

@Suppress("DEPRECATION")
class PassTopicFragmentPagerAdapter(
    private val passClassifier: PassClassifier,
    fragmentManager: FragmentManager
) : FragmentStatePagerAdapter(fragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    private lateinit var topics: Array<String>

    init {
        notifyDataSetChanged()
    }

    override fun notifyDataSetChanged() {
        val topics = passClassifier.getTopics()
        this.topics = topics.toTypedArray()
        super.notifyDataSetChanged()
    }

    override fun getItem(position: Int) = PassListFragment.newInstance(topics[position])

    override fun getItemPosition(`object`: Any) = PagerAdapter.POSITION_NONE

    override fun getCount() = topics.size

    fun getRawTopic(position: Int): String = topics[position]

    override fun getPageTitle(position: Int): String {
        val topic = topics[position]
        val count = passClassifier.topicByIdMap.values.count { it == topic }
        return "$topic ($count)"
    }
}
