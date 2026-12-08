package com.chuckerteam.chucker.internal.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.chuckerteam.chucker.api.ChuckerSessionStatus

@Entity(tableName = "log_sessions")
internal data class LogSession(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "tag")
    val tag: String,
    @ColumnInfo(name = "status")
    var status: String = ChuckerSessionStatus.OPEN,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    var updatedAt: Long,
    @ColumnInfo(name = "closed_at")
    var closedAt: Long? = null,
)
