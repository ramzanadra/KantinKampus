package com.ramza.kantinkampus.ui.orders

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OrderItemAdapter
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.databinding.ActivityOrderDetailBinding
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.DateUtils
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel
import com.ramza.kantinkampus.viewmodel.OrderViewModel

class OrderDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ORDER_ID = "extra_order_id"
    }

    private lateinit var binding: ActivityOrderDetailBinding
    private val orderViewModel: OrderViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private var currentOrder: Order? = null
    private var isUpdatingStatus = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true)

        val orderId = intent.getStringExtra(EXTRA_ORDER_ID).orEmpty()
        if (orderId.isEmpty()) {
            Toast.makeText(this, "ID Pesanan tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupListeners()
        loadOrder(orderId)
    }

    private fun setupListeners() {
        binding.btnBackOrderDetail.setOnClickListener { finish() }

        binding.btnUpdateOrderStatus.setOnClickListener {
            if (isUpdatingStatus) return@setOnClickListener
            showStatusUpdateDialog()
        }
    }

    private fun loadOrder(orderId: String) {
        val orders = KantinKampusApp.prefHelper.getOrders()
        val found = orders.find { it.orderId == orderId }
        if (found != null) {
            currentOrder = found
            displayOrder(found)
        } else {
            Toast.makeText(this, "Pesanan tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun displayOrder(order: Order) {
        binding.tvDetailOrderId.text = "${getString(R.string.order_id_prefix)}${order.orderId}"
        binding.tvDetailOrderDate.text = DateUtils.formatDateTime(order.createdAt)
        binding.tvDetailCustomerName.text = "Pemesan: ${order.userName.ifEmpty { "Mahasiswa" }}"
        binding.tvDetailOrderStatus.text = order.status
        binding.tvDetailOrderTotal.text = CurrencyUtils.formatRupiah(order.totalPrice)

        if (order.note.isNotEmpty()) {
            binding.tvDetailOrderNote.visibility = View.VISIBLE
            binding.tvDetailOrderNote.text = "Catatan: ${order.note}"
        } else {
            binding.tvDetailOrderNote.visibility = View.GONE
        }

        binding.tvDetailPaymentMethod.text = "Metode: ${order.paymentMethod}"

        // Status badge colors
        when (order.status) {
            Order.STATUS_MENUNGGU -> {
                binding.tvDetailOrderStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_menunggu_bg))
                binding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(this, R.color.status_menunggu_text))
            }
            Order.STATUS_DIPROSES -> {
                binding.tvDetailOrderStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_diproses_bg))
                binding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(this, R.color.status_diproses_text))
            }
            Order.STATUS_SIAP -> {
                binding.tvDetailOrderStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_siap_bg))
                binding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(this, R.color.status_siap_text))
            }
            Order.STATUS_SELESAI -> {
                binding.tvDetailOrderStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_selesai_bg))
                binding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(this, R.color.status_selesai_text))
            }
            Order.STATUS_DIBATALKAN -> {
                binding.tvDetailOrderStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_dibatalkan_bg))
                binding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(this, R.color.status_dibatalkan_text))
            }
        }

        binding.rvOrderDetailItems.adapter = OrderItemAdapter(order.items)

        // Show update button for Admin
        val currentUser = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
        if (currentUser?.isAdmin == true) {
            binding.btnUpdateOrderStatus.visibility = View.VISIBLE
        } else {
            binding.btnUpdateOrderStatus.visibility = View.GONE
        }
    }

    private fun showStatusUpdateDialog() {
        val statuses = Order.ALL_STATUSES.toTypedArray()
        val currentIdx = statuses.indexOf(currentOrder?.status ?: Order.STATUS_MENUNGGU)

        var selectedIndex = currentIdx

        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.select_order_status))
            .setSingleChoiceItems(statuses, currentIdx) { _, which ->
                selectedIndex = which
            }
            .setPositiveButton(getString(R.string.btn_confirm)) { _, _ ->
                if (isUpdatingStatus) return@setPositiveButton
                val newStatus = statuses[selectedIndex]
                val orderId = currentOrder?.orderId ?: return@setPositiveButton
                isUpdatingStatus = true
                binding.btnUpdateOrderStatus.isEnabled = false
                binding.btnUpdateOrderStatus.text = getString(R.string.updating_status_label)
                binding.progressBarOrderDetail.visibility = View.VISIBLE
                orderViewModel.updateStatus(orderId, newStatus) { res ->
                    isUpdatingStatus = false
                    binding.btnUpdateOrderStatus.isEnabled = true
                    binding.btnUpdateOrderStatus.text = getString(R.string.btn_update_status)
                    binding.progressBarOrderDetail.visibility = View.GONE
                    if (res is Resource.Success) {
                        currentOrder = currentOrder?.copy(status = newStatus)
                        currentOrder?.let { displayOrder(it) }
                        Toast.makeText(this, "Status berhasil diperbarui: $newStatus", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this,
                            res.message ?: getString(R.string.error_update_status_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }
}
