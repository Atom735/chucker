package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.room.ChuckerDatabase

internal class LogDatabaseRepository(private val database: ChuckerDatabase) : LogRepository {

    private val logDao get() = database.logDao()

    override suspend fun insertLog(record: LogRecord) {
        val id = logDao.insert(record)
        record.id = id
    }

    override suspend fun deleteAllLogs() {
        logDao.deleteAll()
    }

    override suspend fun deleteOldLogs(threshold: Long) {
        logDao.deleteBefore(threshold)
    }

    override suspend fun trimToLimit(limit: Int) {
        logDao.trimToLimit(limit)
    }

    override fun getSortedLogs(): LiveData<List<LogRecord>> = logDao.getSorted()

    override fun getFilteredLogs(minPriority: Int, query: String): LiveData<List<LogRecord>> {
        val like = if (query.isBlank()) "%" else "%$query%"
        return logDao.getFiltered(minPriority, like)
    }

    override fun getLogsByMinPriority(minPriority: Int): LiveData<List<LogRecord>> {
        return logDao.getByMinPriority(minPriority)
    }

    override fun getLog(id: Long): LiveData<LogRecord?> = logDao.getById(id)
}
