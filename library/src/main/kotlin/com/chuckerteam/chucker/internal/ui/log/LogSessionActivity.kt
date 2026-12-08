package com.chuckerteam.chucker.internal.ui.log

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.databinding.ChuckerActivityLogSessionBinding
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.chuckerteam.chucker.internal.support.SessionStatusFormat
import com.chuckerteam.chucker.internal.ui.BaseChuckerActivity
import java.text.DateFormat

internal class LogSessionActivity : BaseChuckerActivity() {

    private lateinit var binding: ChuckerActivityLogSessionBinding

    private val viewModel: LogSessionViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val id = intent.getLongExtra(EXTRA_SESSION_ID, 0L)
                return LogSessionViewModel(id) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ChuckerActivityLogSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val timelineAdapter = LogAdapter(
            onMessageClick = { logId -> LogActivity.start(this, logId) },
            onSessionClick = { }
        )
        binding.timelineRecyclerView.apply {
            setHasFixedSize(true)
            addItemDecoration(DividerItemDecoration(this@LogSessionActivity, DividerItemDecoration.VERTICAL))
            adapter = timelineAdapter
        }

        val dateTimeFormat = DateFormat.getDateTimeInstance()

        viewModel.session.observe(this) { session ->
            if (session == null) {
                finish()
                return@observe
            }
            title = session.name
            val color = SessionStatusFormat.color(this, session.status)
            binding.sessionMeta.setTextColor(color)
            binding.sessionMeta.text = buildString {
                append(session.status)
                append(" · ")
                append(session.tag)
                append(" · ")
                append(dateTimeFormat.format(session.updatedAt))
            }
        }

        viewModel.timeline.observe(this) { records ->
            timelineAdapter.submitList(records.map { LogListItem.MessageItem(it) })
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val EXTRA_SESSION_ID = "session_id"

        fun start(context: Context, sessionId: Long) {
            val intent = Intent(context, LogSessionActivity::class.java)
            intent.putExtra(EXTRA_SESSION_ID, sessionId)
            context.startActivity(intent)
        }
    }
}

internal class LogSessionViewModel(
    sessionId: Long
) : ViewModel() {
    val session = RepositoryProvider.log().getSession(sessionId)
    val timeline = RepositoryProvider.log().getSessionLogs(sessionId)
}
