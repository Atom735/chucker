package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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
)
