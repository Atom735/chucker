package com.chuckerteam.chucker.api

import timber.log.Timber

/**
 * Timber tree that mirrors every log line into [ChuckerCollector] for the in-app Logs tab.
 *
 * Plant alongside [Timber.DebugTree] in debug/beta builds:
 *
 * ```
 * Timber.plant(ChuckerTree(chuckerCollector))
 * ```
 */
public class ChuckerTree(
    private val collector: ChuckerCollector
) : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        collector.onLog(priority, tag, message, t)
    }
}
