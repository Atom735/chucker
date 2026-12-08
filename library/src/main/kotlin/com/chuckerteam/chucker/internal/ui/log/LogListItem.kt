package com.chuckerteam.chucker.internal.ui.log

import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.data.entity.LogSession

internal sealed class LogListItem {
    abstract val sortKey: Long

    data class SessionItem(val session: LogSession) : LogListItem() {
        override val sortKey: Long get() = session.updatedAt
    }

    data class MessageItem(val record: LogRecord) : LogListItem() {
        override val sortKey: Long get() = record.timestamp
    }
}
