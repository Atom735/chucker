package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.LogSession
import com.chuckerteam.chucker.internal.data.entity.TagCount

internal interface LogRepository {

    suspend fun insertLog(record: LogRecord)

    suspend fun insertSession(session: LogSession): Long

    suspend fun updateSession(session: LogSession)

    suspend fun getSessionSync(id: Long): LogSession?

    suspend fun deleteAllLogs()

    suspend fun deleteAllSessions()

    suspend fun deleteOldLogs(threshold: Long)

    suspend fun deleteOldSessions(threshold: Long)

    suspend fun trimLogsToLimit(limit: Int)

    suspend fun trimSessionsToLimit(limit: Int)

    fun getStandaloneLogs(minPriority: Int): LiveData<List<LogRecord>>

    fun getStandaloneFilteredLogs(minPriority: Int, query: String): LiveData<List<LogRecord>>

    fun getStandaloneLogs(
        minPriority: Int,
        tags: Set<String>,
        searchQuery: String
    ): LiveData<List<LogRecord>>

    fun getSessionLogs(sessionId: Long): LiveData<List<LogRecord>>

    fun getSortedSessions(): LiveData<List<LogSession>>

    fun getFilteredSessions(query: String): LiveData<List<LogSession>>

    fun getSessions(tags: Set<String>, searchQuery: String): LiveData<List<LogSession>>

    fun getStandaloneTagCounts(minPriority: Int): LiveData<List<TagCount>>

    fun getSessionTagCounts(): LiveData<List<TagCount>>

    fun getSession(id: Long): LiveData<LogSession?>

    fun getLog(id: Long): LiveData<LogRecord?>
}
