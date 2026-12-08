package com.chuckerteam.chucker.internal.ui.log

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerListItemLogBinding
import com.chuckerteam.chucker.databinding.ChuckerListItemLogSessionBinding
import com.chuckerteam.chucker.internal.data.entity.LogRecordKind
import com.chuckerteam.chucker.internal.support.LogListDiffCallback
import com.chuckerteam.chucker.internal.support.LogPriorityFormat
import com.chuckerteam.chucker.internal.support.SessionStatusFormat
import java.text.DateFormat

internal class LogAdapter(
    private val onMessageClick: (Long) -> Unit,
    private val onSessionClick: (Long) -> Unit
) : ListAdapter<LogListItem, RecyclerView.ViewHolder>(LogListDiffCallback) {

    private val timeFormat: DateFormat = DateFormat.getTimeInstance()

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is LogListItem.SessionItem -> VIEW_SESSION
        is LogListItem.MessageItem -> VIEW_MESSAGE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_SESSION -> SessionViewHolder(
                ChuckerListItemLogSessionBinding.inflate(inflater, parent, false)
            )
            else -> MessageViewHolder(
                ChuckerListItemLogBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is LogListItem.SessionItem -> (holder as SessionViewHolder).bind(item)
            is LogListItem.MessageItem -> (holder as MessageViewHolder).bind(item)
        }
    }

    inner class SessionViewHolder(
        private val binding: ChuckerListItemLogSessionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var sessionId: Long? = null

        init {
            itemView.setOnClickListener {
                sessionId?.let(onSessionClick)
            }
        }

        fun bind(item: LogListItem.SessionItem) {
            val session = item.session
            sessionId = session.id
            val color = SessionStatusFormat.color(itemView.context, session.status)
            binding.status.text = SessionStatusFormat.shortLabel(session.status)
            binding.status.setTextColor(color)
            binding.name.text = session.name
            binding.time.text = timeFormat.format(session.updatedAt)
            binding.meta.text = itemView.context.getString(
                R.string.chucker_session_label
            ) + " · " + session.tag
        }
    }

    inner class MessageViewHolder(
        private val binding: ChuckerListItemLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var logId: Long? = null

        init {
            itemView.setOnClickListener {
                logId?.let(onMessageClick)
            }
        }

        fun bind(item: LogListItem.MessageItem) {
            val record = item.record
            logId = record.id
            val color = LogPriorityFormat.color(itemView.context, record.priority)
            binding.priority.text = if (record.kind == LogRecordKind.STATUS) {
                "S"
            } else {
                LogPriorityFormat.letter(record.priority)
            }
            binding.priority.setTextColor(color)
            binding.tag.text = record.tag.orEmpty().ifBlank { "—" }
            binding.message.text = record.message
            binding.time.text = timeFormat.format(record.timestamp)
        }
    }

    private companion object {
        const val VIEW_SESSION = 1
        const val VIEW_MESSAGE = 2
    }
}
