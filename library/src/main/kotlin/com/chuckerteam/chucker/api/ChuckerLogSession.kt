package com.chuckerteam.chucker.api

import android.util.Log

/**
 * A scoped logging session: open → write logs / change status → close.
 *
 * Mirrors the idea of an HTTP transaction lifecycle (pending → response → done),
 * but for arbitrary app flows (IoMT connect, auth, etc.).
 *
 * Every call also mirrors into logcat via [android.util.Log].
 */
public interface ChuckerLogSession {

    /** Persistent id in Chucker store (0 until first flush on no-op). */
    public val id: Long

    /** Human-readable session name. */
    public val name: String

    /** Logcat / UI tag. */
    public val tag: String

    /** Current status string (see [ChuckerSessionStatus]). */
    public val status: String

    public fun v(message: String): ChuckerLogSession

    public fun d(message: String): ChuckerLogSession

    public fun i(message: String): ChuckerLogSession

    public fun w(message: String, throwable: Throwable? = null): ChuckerLogSession

    public fun e(message: String, throwable: Throwable? = null): ChuckerLogSession

    public fun log(
        priority: Int = Log.DEBUG,
        message: String,
        throwable: Throwable? = null
    ): ChuckerLogSession

    /**
     * Update session status (e.g. [ChuckerSessionStatus.PENDING] → [ChuckerSessionStatus.SUCCESS]).
     * Emits a status event into the session timeline and logcat.
     */
    public fun setStatus(status: String): ChuckerLogSession

    /**
     * Close the session. Defaults to [ChuckerSessionStatus.CLOSED].
     * Further [log]/[setStatus] calls are ignored (or no-op after close).
     */
    public fun close(status: String = ChuckerSessionStatus.CLOSED): ChuckerLogSession
}
