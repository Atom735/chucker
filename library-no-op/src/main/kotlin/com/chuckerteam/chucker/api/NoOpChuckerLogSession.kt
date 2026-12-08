package com.chuckerteam.chucker.api

import android.util.Log
import java.util.concurrent.atomic.AtomicReference

/**
 * Release/no-op session: no Room persistence, but every call goes to logcat.
 */
internal class NoOpChuckerLogSession(
    override val name: String,
    override val tag: String,
    initialStatus: String
) : ChuckerLogSession {

    override val id: Long = 0L
    private val statusRef = AtomicReference(initialStatus)

    override val status: String
        get() = statusRef.get()

    init {
        mirror(Log.INFO, "session OPEN name=$name status=$initialStatus")
    }

    override fun v(message: String): ChuckerLogSession = log(Log.VERBOSE, message)

    override fun d(message: String): ChuckerLogSession = log(Log.DEBUG, message)

    override fun i(message: String): ChuckerLogSession = log(Log.INFO, message)

    override fun w(message: String, throwable: Throwable?): ChuckerLogSession =
        log(Log.WARN, message, throwable)

    override fun e(message: String, throwable: Throwable?): ChuckerLogSession =
        log(Log.ERROR, message, throwable)

    override fun log(priority: Int, message: String, throwable: Throwable?): ChuckerLogSession {
        mirror(priority, message, throwable)
        return this
    }

    override fun setStatus(status: String): ChuckerLogSession {
        statusRef.set(status)
        mirror(Log.INFO, "session STATUS → $status")
        return this
    }

    override fun close(status: String): ChuckerLogSession {
        statusRef.set(status)
        mirror(Log.INFO, "session CLOSE → $status")
        return this
    }

    private fun mirror(priority: Int, message: String, throwable: Throwable? = null) {
        val line = "[ChuckerSession:$name] $message"
        if (throwable != null) {
            Log.println(priority, tag, line + '\n' + Log.getStackTraceString(throwable))
        } else {
            Log.println(priority, tag, line)
        }
    }
}
