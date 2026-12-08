package com.chuckerteam.chucker.api

/**
 * Creates [ChuckerLogSession] instances for structured, stateful logging.
 *
 * Implemented by [ChuckerCollector] (full) / no-op collector (release).
 */
public interface ChuckerSessionFactory {

    /**
     * Open a new session.
     *
     * @param name Display name (shown in Logs UI).
     * @param tag Logcat tag; defaults to [name] if null/blank.
     * @param initialStatus Usually [ChuckerSessionStatus.OPEN].
     */
    public fun openSession(
        name: String,
        tag: String? = null,
        initialStatus: String = ChuckerSessionStatus.OPEN
    ): ChuckerLogSession
}
