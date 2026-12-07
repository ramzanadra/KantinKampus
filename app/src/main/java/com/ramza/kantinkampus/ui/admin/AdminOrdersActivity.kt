package com.ramza.kantinkampus.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OrderAdapter
import com.ramza.kantinkampus.databinding.ActivityAdminOrdersBinding
import com.ramza.kantinkampus.ui.orders.OrderDetailActivity
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.OrderViewModel

class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrdersBinding
    private val orderViewModel: OrderViewModel by viewModels()
    private lateinit var orderAdapter: OrderAdapter
    private var isOpeningDetail = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true)

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        orderViewModel.loadOrders(userId = "", isAdmin = true)
    }

    private fun setupToolbar() {
        binding.btnBackAdminOrders.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList()) { order ->
            if (isOpeningDetail) return@OrderAdapter
            isOpeningDetail = true
            val intent = Intent(this, OrderDetailActivity::class.java).apply {
                putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.orderId)
            }
            startActivity(intent)
        }
        binding.rvAdminAllOrders.adapter = orderAdapter
    }

    private fun observeViewModel() {
        orderViewModel.ordersState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    binding.progressBarAdminOrders.visibility = View.VISIBLE
                    binding.rvAdminAllOrders.visibility = View.GONE
                    binding.includeEmptyAdminOrders.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarAdminOrders.visibility = View.GONE
                    val data = res.data.orEmpty()
                    if (data.isEmpty()) {
                        binding.rvAdminAllOrders.visibility = View.GONE
                        binding.includeEmptyAdminOrders.layoutEmpty.visibility = View.VISIBLE
                        binding.includeEmptyAdminOrders.tvEmptyTitle.text = getString(R.string.empty_orders)
                        binding.includeEmptyAdminOrders.tvEmptyDescription.text = "Belum ada pesanan yang masuk dari mahasiswa."
                    } else {
                        binding.includeEmptyAdminOrders.layoutEmpty.visibility = View.GONE
                        binding.rvAdminAllOrders.visibility = View.VISIBLE
                        orderAdapter.updateData(data)
                    }
                }
                is Resource.Error -> {
                    binding.progressBarAdminOrders.visibility = View.GONE
                    binding.rvAdminAllOrders.visibility = View.GONE
                    binding.includeEmptyAdminOrders.layoutEmpty.visibility = View.VISIBLE
                    binding.includeEmptyAdminOrders.tvEmptyTitle.text = getString(R.string.error_loading_data)
                    binding.includeEmptyAdminOrders.tvEmptyDescription.text =
                        res.message ?: getString(R.string.error_load_orders_failed)
                    Toast.makeText(
                        this,
                        res.message ?: getString(R.string.error_load_orders_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningDetail = false
        orderViewModel.loadOrders(userId = "", isAdmin = true)
    }
}
