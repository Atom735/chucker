package com.chuckerteam.chucker.internal.data.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.chuckerteam.chucker.internal.data.entity.LogSession
import com.chuckerteam.chucker.internal.data.entity.TagCount

@Dao
internal interface LogSessionDao {

    @Insert
    suspend fun insert(session: LogSession): Long

    @Update
    suspend fun update(session: LogSession): Int

    @Query("SELECT * FROM log_sessions ORDER BY updated_at DESC, id DESC")
    fun getSorted(): LiveData<List<LogSession>>

    @Query(
        "SELECT * FROM log_sessions WHERE name LIKE :query OR tag LIKE :query OR status LIKE :query " +
            "ORDER BY updated_at DESC, id DESC"
    )
    fun getFiltered(query: String): LiveData<List<LogSession>>

    @Query(
        "SELECT * FROM log_sessions WHERE tag IN (:tags) " +
            "ORDER BY updated_at DESC, id DESC"
    )
    fun getByTags(tags: List<String>): LiveData<List<LogSession>>

    @Query(
        "SELECT * FROM log_sessions WHERE tag IN (:tags) " +
            "AND (name LIKE :query OR tag LIKE :query OR status LIKE :query) " +
            "ORDER BY updated_at DESC, id DESC"
    )
    fun getByTagsFiltered(tags: List<String>, query: String): LiveData<List<LogSession>>

    @Query(
        "SELECT tag AS tag, COUNT(*) AS count FROM log_sessions " +
            "WHERE tag IS NOT NULL AND tag != '' " +
            "GROUP BY tag ORDER BY count DESC, tag ASC"
    )
    fun getTagCounts(): LiveData<List<TagCount>>

    @Query("SELECT * FROM log_sessions WHERE id = :id")
    fun getById(id: Long): LiveData<LogSession?>

    @Query("SELECT * FROM log_sessions WHERE id = :id")
    suspend fun getByIdSync(id: Long): LogSession?

    @Query("DELETE FROM log_sessions")
    suspend fun deleteAll(): Int

    @Query("DELETE FROM log_sessions WHERE updated_at <= :threshold")
    suspend fun deleteBefore(threshold: Long): Int

    @Query(
        "DELETE FROM log_sessions WHERE id NOT IN (" +
            "SELECT id FROM log_sessions ORDER BY updated_at DESC, id DESC LIMIT :limit" +
            ")"
    )
    suspend fun trimToLimit(limit: Int): Int
}
