package com.chuckerteam.chucker.internal.ui

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.internal.ui.log.LogsListFragment
import com.chuckerteam.chucker.internal.ui.network.NetworkListFragment

internal class MainPagerAdapter(
    context: Context,
    fm: FragmentManager
) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    private val titles = arrayOf(
        context.getString(R.string.chucker_tab_network),
        context.getString(R.string.chucker_tab_logs)
    )

    override fun getItem(position: Int): Fragment = when (position) {
        PAGE_NETWORK -> NetworkListFragment()
        PAGE_LOGS -> LogsListFragment()
        else -> throw IllegalArgumentException("Unknown page $position")
    }

    override fun getCount(): Int = titles.size

    override fun getPageTitle(position: Int): CharSequence = titles[position]

    companion object {
        const val PAGE_NETWORK = 0
        const val PAGE_LOGS = 1
    }
}
