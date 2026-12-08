package com.chuckerteam.chucker.api

import android.util.Log

/**
 * No-op session: still mirrors to logcat so release builds keep Log.println output.
 */
public interface ChuckerLogSession {
    public val id: Long
    public val name: String
    public val tag: String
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

    public fun setStatus(status: String): ChuckerLogSession
    public fun close(status: String = ChuckerSessionStatus.CLOSED): ChuckerLogSession
}
