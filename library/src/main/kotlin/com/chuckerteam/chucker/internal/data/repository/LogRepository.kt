package com.chuckerteam.chucker.internal.data.repository

import androidx.lifecycle.LiveData
import com.chuckerteam.chucker.internal.data.entity.LogRecord

internal interface LogRepository {

    suspend fun insertLog(record: LogRecord)

    suspend fun deleteAllLogs()

    suspend fun deleteOldLogs(threshold: Long)

    suspend fun trimToLimit(limit: Int)

    fun getSortedLogs(): LiveData<List<LogRecord>>

    fun getFilteredLogs(minPriority: Int, query: String): LiveData<List<LogRecord>>

    fun getLogsByMinPriority(minPriority: Int): LiveData<List<LogRecord>>

    fun getLog(id: Long): LiveData<LogRecord?>
}
