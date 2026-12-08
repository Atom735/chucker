package com.chuckerteam.chucker.internal.data.entity

/**
 * Aggregate count of log rows / sessions for a given tag (Room projection).
 */
internal data class TagCount(
    val tag: String,
    val count: Int
)
