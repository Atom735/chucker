package com.chuckerteam.chucker.internal.support

import android.util.Log
import com.chuckerteam.chucker.api.ChuckerLogSession
import com.chuckerteam.chucker.api.ChuckerSessionStatus
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.LogRecordKind
import com.chuckerteam.chucker.internal.data.entity.LogSession
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.PrintWriter
import java.io.StringWriter
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class RealChuckerLogSession(
    private val scope: CoroutineScope,
    private val doMaintenance: suspend () -> Unit,
    name: String,
    tag: String,
    initialStatus: String
) : ChuckerLogSession {

    private val mutex = Mutex()
    private val closed = AtomicBoolean(false)
    private val statusRef = AtomicReference(initialStatus)
    private val idRef = AtomicReference(0L)

    override val name: String = name
    override val tag: String = tag

    override val id: Long
        get() = idRef.get()

    override val status: String
        get() = statusRef.get()

    init {
        val now = System.currentTimeMillis()
        val session = LogSession(
            name = name,
            tag = tag,
            status = initialStatus,
            createdAt = now,
            updatedAt = now
        )
        runBlocking {
            withContext(Dispatchers.IO) {
                val newId = RepositoryProvider.log().insertSession(session)
                idRef.set(newId)
            }
        }
        mirrorToLogcat(Log.INFO, "session OPEN name=$name status=$initialStatus id=${idRef.get()}")
        appendStatusEvent(initialStatus, now)
    }

    override fun v(message: String): ChuckerLogSession = log(Log.VERBOSE, message)

    override fun d(message: String): ChuckerLogSession = log(Log.DEBUG, message)

    override fun i(message: String): ChuckerLogSession = log(Log.INFO, message)

    override fun w(message: String, throwable: Throwable?): ChuckerLogSession =
        log(Log.WARN, message, throwable)

    override fun e(message: String, throwable: Throwable?): ChuckerLogSession =
        log(Log.ERROR, message, throwable)

    override fun log(priority: Int, message: String, throwable: Throwable?): ChuckerLogSession {
        if (closed.get()) {
            mirrorToLogcat(Log.WARN, "session already closed, drop: $message")
            return this
        }
        mirrorToLogcat(priority, message, throwable)
        val sessionId = idRef.get()
        val record = LogRecord(
            timestamp = System.currentTimeMillis(),
            priority = priority,
            tag = tag,
            message = message,
            throwable = throwable?.let { stackTraceOf(it) },
            sessionId = sessionId,
            kind = LogRecordKind.MESSAGE
        )
        scope.launch {
            withContext(Dispatchers.IO) {
                mutex.withLock {
                    RepositoryProvider.log().insertLog(record)
                    touchSession()
                    doMaintenance()
                }
            }
        }
        return this
    }

    override fun setStatus(status: String): ChuckerLogSession {
        if (closed.get()) {
            mirrorToLogcat(Log.WARN, "session already closed, drop status=$status")
            return this
        }
        statusRef.set(status)
        mirrorToLogcat(Log.INFO, "session STATUS → $status")
        appendStatusEvent(status, System.currentTimeMillis())
        if (ChuckerSessionStatus.isTerminal(status)) {
            closed.set(true)
        }
        return this
    }

    override fun close(status: String): ChuckerLogSession {
        if (!closed.compareAndSet(false, true) && ChuckerSessionStatus.isTerminal(statusRef.get())) {
            return this
        }
        closed.set(true)
        statusRef.set(status)
        mirrorToLogcat(Log.INFO, "session CLOSE → $status")
        val now = System.currentTimeMillis()
        scope.launch {
            withContext(Dispatchers.IO) {
                mutex.withLock {
                    val session = RepositoryProvider.log().getSessionSync(idRef.get()) ?: return@withLock
                    session.status = status
                    session.updatedAt = now
                    session.closedAt = now
                    RepositoryProvider.log().updateSession(session)
                    RepositoryProvider.log().insertLog(
                        LogRecord(
                            timestamp = now,
                            priority = Log.INFO,
                            tag = tag,
                            message = "STATUS → $status",
                            sessionId = session.id,
                            kind = LogRecordKind.STATUS
                        )
                    )
                    doMaintenance()
                }
            }
        }
        return this
    }

    private fun appendStatusEvent(status: String, timestamp: Long) {
        val sessionId = idRef.get()
        scope.launch {
            withContext(Dispatchers.IO) {
                mutex.withLock {
                    if (sessionId == 0L) return@withLock
                    RepositoryProvider.log().insertLog(
                        LogRecord(
                            timestamp = timestamp,
                            priority = Log.INFO,
                            tag = tag,
                            message = "STATUS → $status",
                            sessionId = sessionId,
                            kind = LogRecordKind.STATUS
                        )
                    )
                    val session = RepositoryProvider.log().getSessionSync(sessionId) ?: return@withLock
                    session.status = status
                    session.updatedAt = timestamp
                    if (ChuckerSessionStatus.isTerminal(status)) {
                        session.closedAt = timestamp
                    }
                    RepositoryProvider.log().updateSession(session)
                    doMaintenance()
                }
            }
        }
    }

    private suspend fun touchSession() {
        val session = RepositoryProvider.log().getSessionSync(idRef.get()) ?: return
        session.updatedAt = System.currentTimeMillis()
        RepositoryProvider.log().updateSession(session)
    }

    private fun mirrorToLogcat(priority: Int, message: String, throwable: Throwable? = null) {
        val line = "[ChuckerSession:$name] $message"
        if (throwable != null) {
            Log.println(priority, tag, line + '\n' + Log.getStackTraceString(throwable))
        } else {
            Log.println(priority, tag, line)
        }
    }

    private companion object {
        fun stackTraceOf(throwable: Throwable): String {
            val writer = StringWriter()
            throwable.printStackTrace(PrintWriter(writer))
            return writer.toString()
        }
    }
}
