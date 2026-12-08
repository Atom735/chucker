package com.chuckerteam.chucker.internal.ui.network

import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DividerItemDecoration
import com.chuckerteam.chucker.databinding.ChuckerFragmentNetworkListBinding
import com.chuckerteam.chucker.internal.ui.MainViewModel
import com.chuckerteam.chucker.internal.ui.transaction.TransactionActivity
import com.chuckerteam.chucker.internal.ui.transaction.TransactionAdapter

internal class NetworkListFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private var binding: ChuckerFragmentNetworkListBinding? = null
    private lateinit var transactionsAdapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewBinding = ChuckerFragmentNetworkListBinding.inflate(inflater, container, false)
        binding = viewBinding
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewBinding = binding ?: return

        transactionsAdapter = TransactionAdapter(requireContext()) { transactionId ->
            TransactionActivity.start(requireContext(), transactionId)
        }

        viewBinding.tutorialLink.movementMethod = LinkMovementMethod.getInstance()
        viewBinding.transactionsRecyclerView.apply {
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
            )
            adapter = transactionsAdapter
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactionTuples ->
            transactionsAdapter.submitList(transactionTuples)
            viewBinding.tutorialGroup.isVisible = transactionTuples.isEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
