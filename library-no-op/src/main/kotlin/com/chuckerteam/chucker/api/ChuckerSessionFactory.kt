package com.chuckerteam.chucker.api

/**
 * Creates [ChuckerLogSession] instances (no-op artifact still writes to logcat).
 */
public interface ChuckerSessionFactory {
    public fun openSession(
        name: String,
        tag: String? = null,
        initialStatus: String = ChuckerSessionStatus.OPEN
    ): ChuckerLogSession
}
