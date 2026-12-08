package com.chuckerteam.chucker.internal.ui.log

/**
 * Quick-filter chip model for Logs tab (Pulse-style labels with counts).
 */
internal data class LogTagFilter(
    val tag: String,
    val count: Int,
    val selected: Boolean
)
