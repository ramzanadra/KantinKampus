package com.ramza.kantinkampus.ui.orders

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OrderAdapter
import com.ramza.kantinkampus.databinding.FragmentOrdersBinding
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel
import com.ramza.kantinkampus.viewmodel.OrderViewModel

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private val orderViewModel: OrderViewModel by activityViewModels()

    private lateinit var orderAdapter: OrderAdapter
    private var isOpeningDetail = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        loadOrders()
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList()) { order ->
            if (isOpeningDetail) return@OrderAdapter
            isOpeningDetail = true
            val intent = Intent(requireContext(), OrderDetailActivity::class.java).apply {
                putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.orderId)
            }
            startActivity(intent)
        }
        binding.rvOrders.adapter = orderAdapter

        binding.includeErrorOrders.btnRetry.setOnClickListener {
            loadOrders()
        }
    }

    private fun loadOrders() {
        val user = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
        val uid = user?.uid.orEmpty()
        val isAdmin = user?.isAdmin ?: false
        orderViewModel.loadOrders(uid, isAdmin)
    }

    private fun observeViewModel() {
        orderViewModel.ordersState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> {
                    binding.progressBarOrders.visibility = View.VISIBLE
                    binding.rvOrders.visibility = View.GONE
                    binding.includeEmptyOrders.layoutEmpty.visibility = View.GONE
                    binding.includeErrorOrders.layoutError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarOrders.visibility = View.GONE
                    val list = res.data.orEmpty()
                    if (list.isEmpty()) {
                        binding.rvOrders.visibility = View.GONE
                        binding.includeEmptyOrders.layoutEmpty.visibility = View.VISIBLE
                        binding.includeEmptyOrders.tvEmptyTitle.text = getString(R.string.empty_orders)
                        binding.includeEmptyOrders.tvEmptyDescription.text = getString(R.string.empty_orders_desc)
                    } else {
                        binding.includeEmptyOrders.layoutEmpty.visibility = View.GONE
                        binding.rvOrders.visibility = View.VISIBLE
                        orderAdapter.updateData(list)
                    }
                    binding.includeErrorOrders.layoutError.visibility = View.GONE
                }
                is Resource.Error -> {
                    binding.progressBarOrders.visibility = View.GONE
                    binding.rvOrders.visibility = View.GONE
                    binding.includeEmptyOrders.layoutEmpty.visibility = View.GONE
                    binding.includeErrorOrders.layoutError.visibility = View.VISIBLE
                }
            }
        }
    }

    fun refreshOrders() {
        if (isAdded) {
            loadOrders()
        }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && isAdded) {
            loadOrders()
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningDetail = false
        loadOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
