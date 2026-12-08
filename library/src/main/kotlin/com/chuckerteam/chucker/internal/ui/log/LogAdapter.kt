package com.chuckerteam.chucker.internal.ui.log

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chuckerteam.chucker.databinding.ChuckerListItemLogBinding
import com.chuckerteam.chucker.internal.data.entity.LogRecord
import com.chuckerteam.chucker.internal.support.LogDiffCallback
import com.chuckerteam.chucker.internal.support.LogPriorityFormat
import java.text.DateFormat

internal class LogAdapter(
    private val onLogClick: (Long) -> Unit
) : ListAdapter<LogRecord, LogAdapter.LogViewHolder>(LogDiffCallback) {

    private val timeFormat: DateFormat = DateFormat.getTimeInstance()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ChuckerListItemLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(
        private val binding: ChuckerListItemLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var logId: Long? = null

        init {
            itemView.setOnClickListener {
                logId?.let(onLogClick)
            }
        }

        fun bind(record: LogRecord) {
            logId = record.id
            val color = LogPriorityFormat.color(itemView.context, record.priority)
            binding.priority.text = LogPriorityFormat.letter(record.priority)
            binding.priority.setTextColor(color)
            binding.tag.text = record.tag.orEmpty().ifBlank { "—" }
            binding.message.text = record.message
            binding.time.text = timeFormat.format(record.timestamp)
        }
    }
}
