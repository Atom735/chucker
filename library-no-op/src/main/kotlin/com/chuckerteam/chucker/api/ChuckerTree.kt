package com.chuckerteam.chucker.api

import timber.log.Timber

/**
 * No-op Timber tree for release builds.
 */
@Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
public class ChuckerTree(
    private val collector: ChuckerCollector
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Empty method for the library-no-op artifact
    }
}
