package com.chuckerteam.chucker.internal.ui.log

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.databinding.ChuckerFragmentLogsListBinding
import com.chuckerteam.chucker.internal.ui.MainViewModel
import com.google.android.material.chip.Chip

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

        viewModel.tagFilters.observe(viewLifecycleOwner) { filters ->
            val total = viewModel.allTagsTotal.value ?: filters.sumOf { it.count }
            val selectedEmpty = filters.none { it.selected }
            rebuildTagChips(filters, total, selectedEmpty)
        }

        viewModel.allTagsTotal.observe(viewLifecycleOwner) { total ->
            val filters = viewModel.tagFilters.value.orEmpty()
            val selectedEmpty = filters.none { it.selected }
            rebuildTagChips(filters, total ?: 0, selectedEmpty)
        }
    }

    private fun rebuildTagChips(
        filters: List<LogTagFilter>,
        total: Int,
        allSelected: Boolean
    ) {
        val viewBinding = binding ?: return
        val group = viewBinding.tagFilterChipGroup
        group.removeAllViews()

        viewBinding.tagFiltersScroll.isVisible = filters.isNotEmpty() || total > 0
        if (filters.isEmpty() && total == 0) {
            return
        }

        group.addView(
            createFilterChip(
                text = getString(R.string.chucker_tag_filter_all, total),
                checked = allSelected,
                onClick = { viewModel.clearTagFilters() }
            )
        )

        filters.forEach { filter ->
            group.addView(
                createFilterChip(
                    text = getString(R.string.chucker_tag_filter_item, filter.tag, filter.count),
                    checked = filter.selected,
                    onClick = { viewModel.toggleTagFilter(filter.tag) }
                )
            )
        }
    }

    private fun createFilterChip(
        text: String,
        checked: Boolean,
        onClick: () -> Unit
    ): Chip {
        return Chip(requireContext()).apply {
            this.text = text
            isCheckable = true
            isChecked = checked
            isClickable = true
            setOnClickListener { onClick() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
