package com.chuckerteam.chucker.internal.ui.log

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerActivityLogBinding
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.chuckerteam.chucker.internal.support.LogPriorityFormat
import com.chuckerteam.chucker.internal.ui.BaseChuckerActivity
import java.text.DateFormat

internal class LogActivity : BaseChuckerActivity() {

    private lateinit var binding: ChuckerActivityLogBinding

    private val viewModel: LogViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val id = intent.getLongExtra(EXTRA_LOG_ID, 0L)
                return LogViewModel(id) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ChuckerActivityLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.chucker_log_details)

        val dateTimeFormat = DateFormat.getDateTimeInstance()

        viewModel.log.observe(this) { record ->
            if (record == null) {
                finish()
                return@observe
            }
            val letter = LogPriorityFormat.letter(record.priority)
            val color = LogPriorityFormat.color(this, record.priority)
            binding.meta.text = buildString {
                append(letter)
                append("  ")
                append(record.tag.orEmpty().ifBlank { "—" })
                append("  ")
                append(dateTimeFormat.format(record.timestamp))
            }
            binding.meta.setTextColor(color)
            binding.message.text = record.message
            val throwable = record.throwable
            binding.throwable.isVisible = !throwable.isNullOrBlank()
            binding.throwable.text = throwable
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val EXTRA_LOG_ID = "log_id"

        fun start(context: Context, logId: Long) {
            val intent = Intent(context, LogActivity::class.java)
            intent.putExtra(EXTRA_LOG_ID, logId)
            context.startActivity(intent)
        }
    }
}

internal class LogViewModel(
    logId: Long
) : ViewModel() {
    val log = RepositoryProvider.log().getLog(logId)
}
