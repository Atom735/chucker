package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.LogSession
import com.chuckerteam.chucker.internal.data.room.ChuckerDatabase

internal class LogDatabaseRepository(private val database: ChuckerDatabase) : LogRepository {

    private val logDao get() = database.logDao()
    private val sessionDao get() = database.logSessionDao()

    override suspend fun insertLog(record: LogRecord) {
        val id = logDao.insert(record)
        record.id = id
    }

    override suspend fun insertSession(session: LogSession): Long {
        val id = sessionDao.insert(session)
        session.id = id
        return id
    }

    override suspend fun updateSession(session: LogSession) {
        sessionDao.update(session)
    }

    override suspend fun getSessionSync(id: Long): LogSession? = sessionDao.getByIdSync(id)

    override suspend fun deleteAllLogs() {
        logDao.deleteAll()
    }

    override suspend fun deleteAllSessions() {
        sessionDao.deleteAll()
    }

    override suspend fun deleteOldLogs(threshold: Long) {
        logDao.deleteBefore(threshold)
    }

    override suspend fun deleteOldSessions(threshold: Long) {
        sessionDao.deleteBefore(threshold)
    }

    override suspend fun trimLogsToLimit(limit: Int) {
        logDao.trimToLimit(limit)
    }

    override suspend fun trimSessionsToLimit(limit: Int) {
        sessionDao.trimToLimit(limit)
    }

    override fun getStandaloneLogs(minPriority: Int): LiveData<List<LogRecord>> {
        return logDao.getStandaloneByMinPriority(minPriority)
    }

    override fun getStandaloneFilteredLogs(minPriority: Int, query: String): LiveData<List<LogRecord>> {
        val like = if (query.isBlank()) "%" else "%$query%"
        return logDao.getStandaloneFiltered(minPriority, like)
    }

    override fun getSessionLogs(sessionId: Long): LiveData<List<LogRecord>> {
        return logDao.getBySession(sessionId)
    }

    override fun getSortedSessions(): LiveData<List<LogSession>> = sessionDao.getSorted()

    override fun getFilteredSessions(query: String): LiveData<List<LogSession>> {
        val like = if (query.isBlank()) "%" else "%$query%"
        return sessionDao.getFiltered(like)
    }

    override fun getSession(id: Long): LiveData<LogSession?> = sessionDao.getById(id)

    override fun getLog(id: Long): LiveData<LogRecord?> = logDao.getById(id)
}
