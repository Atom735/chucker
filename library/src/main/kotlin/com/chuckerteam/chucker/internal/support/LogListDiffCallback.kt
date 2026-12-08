package com.chuckerteam.chucker.internal.support

import androidx.recyclerview.widget.DiffUtil
import com.chuckerteam.chucker.internal.ui.log.LogListItem

internal object LogListDiffCallback : DiffUtil.ItemCallback<LogListItem>() {
    override fun areItemsTheSame(oldItem: LogListItem, newItem: LogListItem): Boolean {
        return when {
            oldItem is LogListItem.SessionItem && newItem is LogListItem.SessionItem ->
                oldItem.session.id == newItem.session.id
            oldItem is LogListItem.MessageItem && newItem is LogListItem.MessageItem ->
                oldItem.record.id == newItem.record.id
            else -> false
        }
    }

    override fun areContentsTheSame(oldItem: LogListItem, newItem: LogListItem): Boolean {
        return oldItem == newItem
    }
}
