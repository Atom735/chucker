package com.chuckerteam.chucker.internal.ui.log

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.databinding.ChuckerFragmentLogsListBinding
import com.chuckerteam.chucker.internal.ui.MainViewModel

internal class LogsListFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private var binding: ChuckerFragmentLogsListBinding? = null
    private lateinit var logsAdapter: LogAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewBinding = ChuckerFragmentLogsListBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewBinding = binding ?: return

        logsAdapter = LogAdapter(
            onMessageClick = { logId -> LogActivity.start(requireContext(), logId) },
            onSessionClick = { sessionId -> LogSessionActivity.start(requireContext(), sessionId) }
        )

        viewBinding.logsRecyclerView.apply {
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
            )
            adapter = logsAdapter
        }

        viewModel.logFeed.observe(viewLifecycleOwner) { items ->
            logsAdapter.submitList(items)
            viewBinding.emptyLogsView.isVisible = items.isEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
