package com.chuckerteam.chucker.internal.data.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.TagCount

@Dao
internal interface LogRecordDao {

    @Insert
    suspend fun insert(record: LogRecord): Long

    @Query(
        "SELECT * FROM logs WHERE session_id IS NULL AND priority >= :minPriority " +
            "ORDER BY timestamp DESC, id DESC"
    )
    fun getStandaloneByMinPriority(minPriority: Int): LiveData<List<LogRecord>>

    @Query(
        "SELECT * FROM logs WHERE session_id IS NULL AND priority >= :minPriority " +
            "AND (tag LIKE :query OR message LIKE :query) " +
            "ORDER BY timestamp DESC, id DESC"
    )
    fun getStandaloneFiltered(minPriority: Int, query: String): LiveData<List<LogRecord>>

    @Query(
        "SELECT * FROM logs WHERE session_id IS NULL AND priority >= :minPriority " +
            "AND tag IN (:tags) " +
            "ORDER BY timestamp DESC, id DESC"
    )
    fun getStandaloneByTags(minPriority: Int, tags: List<String>): LiveData<List<LogRecord>>

    @Query(
        "SELECT * FROM logs WHERE session_id IS NULL AND priority >= :minPriority " +
            "AND tag IN (:tags) " +
            "AND (tag LIKE :query OR message LIKE :query) " +
            "ORDER BY timestamp DESC, id DESC"
    )
    fun getStandaloneByTagsFiltered(
        minPriority: Int,
        tags: List<String>,
        query: String
    ): LiveData<List<LogRecord>>

    @Query(
        "SELECT tag AS tag, COUNT(*) AS count FROM logs " +
            "WHERE session_id IS NULL AND priority >= :minPriority " +
            "AND tag IS NOT NULL AND tag != '' " +
            "GROUP BY tag ORDER BY count DESC, tag ASC"
    )
    fun getStandaloneTagCounts(minPriority: Int): LiveData<List<TagCount>>

    @Query(
        "SELECT * FROM logs WHERE session_id = :sessionId " +
            "ORDER BY timestamp ASC, id ASC"
    )
    fun getBySession(sessionId: Long): LiveData<List<LogRecord>>

    @Query("SELECT * FROM logs WHERE id = :id")
    fun getById(id: Long): LiveData<LogRecord?>

    @Query("DELETE FROM logs")
    suspend fun deleteAll(): Int

    @Query("DELETE FROM logs WHERE timestamp <= :threshold")
    suspend fun deleteBefore(threshold: Long): Int

    @Query("DELETE FROM logs WHERE session_id = :sessionId")
    suspend fun deleteBySession(sessionId: Long): Int

    @Query(
        "DELETE FROM logs WHERE id NOT IN (" +
            "SELECT id FROM logs ORDER BY timestamp DESC, id DESC LIMIT :limit" +
            ")"
    )
    suspend fun trimToLimit(limit: Int): Int

    @Query("SELECT COUNT(*) FROM logs")
    suspend fun count(): Int
}
