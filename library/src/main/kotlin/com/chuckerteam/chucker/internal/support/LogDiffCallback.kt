package com.chuckerteam.chucker.internal.support

import androidx.recyclerview.widget.DiffUtil
import com.chuckerteam.chucker.internal.data.entity.LogRecord

internal object LogDiffCallback : DiffUtil.ItemCallback<LogRecord>() {
    override fun areItemsTheSame(oldItem: LogRecord, newItem: LogRecord): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: LogRecord, newItem: LogRecord): Boolean {
        return oldItem == newItem
    }
}
