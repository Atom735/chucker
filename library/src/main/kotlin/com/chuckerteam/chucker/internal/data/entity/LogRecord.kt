package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

internal object LogRecordKind {
    const val MESSAGE: String = "MESSAGE"
    const val STATUS: String = "STATUS"
}

@Entity(tableName = "logs")
internal data class LogRecord(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0,
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,
    @ColumnInfo(name = "priority")
    val priority: Int,
    @ColumnInfo(name = "tag")
    val tag: String?,
    @ColumnInfo(name = "message")
    val message: String,
    @ColumnInfo(name = "throwable")
    val throwable: String? = null,
    @ColumnInfo(name = "session_id", index = true)
    val sessionId: Long? = null,
    @ColumnInfo(name = "kind")
    val kind: String = LogRecordKind.MESSAGE,
)
