package com.chuckerteam.chucker.internal.ui

import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.chuckerteam.chucker.internal.data.entity.HttpTransaction
import com.chuckerteam.chucker.internal.data.entity.HttpTransactionTuple
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.LogSession
import com.chuckerteam.chucker.internal.data.entity.TagCount
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.chuckerteam.chucker.internal.support.NotificationHelper
import com.chuckerteam.chucker.internal.ui.log.LogListItem
import com.chuckerteam.chucker.internal.ui.log.LogTagFilter
import kotlinx.coroutines.launch

internal class MainViewModel : ViewModel() {

    private data class LogQuery(
        val minPriority: Int,
        val searchQuery: String,
        val selectedTags: Set<String>
    )

    private val networkFilter = MutableLiveData("")
    private val logQuery = MutableLiveData(
        LogQuery(minPriority = Log.VERBOSE, searchQuery = "", selectedTags = emptySet())
    )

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

    private val standaloneLogs: LiveData<List<LogRecord>> = logQuery.switchMap { query ->
        RepositoryProvider.log().getStandaloneLogs(
            minPriority = query.minPriority,
            tags = query.selectedTags,
            searchQuery = query.searchQuery
        )
    }

    private val sessions: LiveData<List<LogSession>> = logQuery.switchMap { query ->
        RepositoryProvider.log().getSessions(
            tags = query.selectedTags,
            searchQuery = query.searchQuery
        )
    }

    val logFeed: LiveData<List<LogListItem>> = object : MediatorLiveData<List<LogListItem>>() {
        private var latestSessions: List<LogSession> = emptyList()
        private var latestLogs: List<LogRecord> = emptyList()

        init {
            addSource(sessions) { list ->
                latestSessions = list.orEmpty()
                emit()
            }
            addSource(standaloneLogs) { list ->
                latestLogs = list.orEmpty()
                emit()
            }
        }

        private fun emit() {
            val items = buildList {
                latestSessions.forEach { add(LogListItem.SessionItem(it)) }
                latestLogs.forEach { add(LogListItem.MessageItem(it)) }
            }.sortedByDescending { it.sortKey }
            value = items
        }
    }

    private val logTagCounts: LiveData<List<TagCount>> = logQuery.switchMap { query ->
        RepositoryProvider.log().getStandaloneTagCounts(query.minPriority)
    }

    private val sessionTagCounts: LiveData<List<TagCount>> =
        RepositoryProvider.log().getSessionTagCounts()

    val tagFilters: LiveData<List<LogTagFilter>> = object : MediatorLiveData<List<LogTagFilter>>() {
        private var logs: List<TagCount> = emptyList()
        private var sessionsCounts: List<TagCount> = emptyList()
        private var selected: Set<String> = emptySet()

        init {
            addSource(logTagCounts) {
                logs = it.orEmpty()
                emit()
            }
            addSource(sessionTagCounts) {
                sessionsCounts = it.orEmpty()
                emit()
            }
            addSource(logQuery) {
                selected = it?.selectedTags.orEmpty()
                emit()
            }
        }

        private fun emit() {
            val merged = linkedMapOf<String, Int>()
            logs.forEach { merged[it.tag] = (merged[it.tag] ?: 0) + it.count }
            sessionsCounts.forEach { merged[it.tag] = (merged[it.tag] ?: 0) + it.count }
            value = merged.entries
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .map { (tag, count) ->
                    LogTagFilter(
                        tag = tag,
                        count = count,
                        selected = selected.contains(tag)
                    )
                }
        }
    }

    /** Total messages+sessions for the "All" chip (unfiltered by tag). */
    val allTagsTotal: LiveData<Int> = object : MediatorLiveData<Int>() {
        private var logs: List<TagCount> = emptyList()
        private var sessionsCounts: List<TagCount> = emptyList()

        init {
            addSource(logTagCounts) {
                logs = it.orEmpty()
                emit()
            }
            addSource(sessionTagCounts) {
                sessionsCounts = it.orEmpty()
                emit()
            }
        }

        private fun emit() {
            value = logs.sumOf { it.count } + sessionsCounts.sumOf { it.count }
        }
    }

    val selectedTags: LiveData<Set<String>> = object : MediatorLiveData<Set<String>>() {
        init {
            addSource(logQuery) { value = it?.selectedTags.orEmpty() }
        }
    }

    suspend fun getAllTransactions(): List<HttpTransaction> =
        RepositoryProvider.transaction().getAllTransactions()

    fun updateNetworkFilter(searchQuery: String) {
        networkFilter.value = searchQuery
    }

    fun updateLogsFilter(searchQuery: String) {
        val current = logQuery.value ?: return
        logQuery.value = current.copy(searchQuery = searchQuery)
    }

    fun updateMinLogPriority(priority: Int) {
        val current = logQuery.value ?: return
        logQuery.value = current.copy(minPriority = priority)
    }

    fun toggleTagFilter(tag: String) {
        val current = logQuery.value ?: return
        val next = current.selectedTags.toMutableSet()
        if (!next.add(tag)) {
            next.remove(tag)
        }
        logQuery.value = current.copy(selectedTags = next)
    }

    fun clearTagFilters() {
        val current = logQuery.value ?: return
        if (current.selectedTags.isEmpty()) return
        logQuery.value = current.copy(selectedTags = emptySet())
    }

    fun clearAll() {
        viewModelScope.launch {
            RepositoryProvider.transaction().deleteAllTransactions()
            RepositoryProvider.log().deleteAllLogs()
            RepositoryProvider.log().deleteAllSessions()
        }
        NotificationHelper.clearBuffer()
    }
}
