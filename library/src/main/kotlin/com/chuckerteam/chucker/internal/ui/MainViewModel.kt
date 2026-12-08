package com.chuckerteam.chucker.internal.ui

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.chuckerteam.chucker.internal.data.entity.HttpTransaction
import com.chuckerteam.chucker.internal.data.entity.HttpTransactionTuple
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.chuckerteam.chucker.internal.support.NotificationHelper
import kotlinx.coroutines.launch

internal class MainViewModel : ViewModel() {

    private data class LogQuery(
        val minPriority: Int,
        val searchQuery: String
    )

    private val networkFilter = MutableLiveData("")
    private val logQuery = MutableLiveData(LogQuery(Log.VERBOSE, ""))

    val transactions: LiveData<List<HttpTransactionTuple>> = networkFilter.switchMap { searchQuery ->
        with(RepositoryProvider.transaction()) {
            when {
                searchQuery.isNullOrBlank() -> {
                    getSortedTransactionTuples()
                }
                TextUtils.isDigitsOnly(searchQuery) -> {
                    getFilteredTransactionTuples(searchQuery, "")
                }
                else -> {
                    getFilteredTransactionTuples("", searchQuery)
                }
            }
        }
    }

    val logs: LiveData<List<LogRecord>> = logQuery.switchMap { query ->
        with(RepositoryProvider.log()) {
            if (query.searchQuery.isBlank()) {
                getLogsByMinPriority(query.minPriority)
            } else {
                getFilteredLogs(query.minPriority, query.searchQuery)
            }
        }
    }

    suspend fun getAllTransactions(): List<HttpTransaction> =
        RepositoryProvider.transaction().getAllTransactions()

    fun updateNetworkFilter(searchQuery: String) {
        networkFilter.value = searchQuery
    }

    fun updateLogsFilter(searchQuery: String) {
        val current = logQuery.value ?: LogQuery(Log.VERBOSE, "")
        logQuery.value = current.copy(searchQuery = searchQuery)
    }

    fun updateMinLogPriority(priority: Int) {
        val current = logQuery.value ?: LogQuery(Log.VERBOSE, "")
        logQuery.value = current.copy(minPriority = priority)
    }

    fun clearAll() {
        viewModelScope.launch {
            RepositoryProvider.transaction().deleteAllTransactions()
            RepositoryProvider.log().deleteAllLogs()
        }
        NotificationHelper.clearBuffer()
    }
}
