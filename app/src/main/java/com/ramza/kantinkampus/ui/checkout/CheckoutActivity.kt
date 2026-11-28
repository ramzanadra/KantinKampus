package com.ramza.kantinkampus.ui.checkout

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OrderItemAdapter
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.data.model.OrderItem
import com.ramza.kantinkampus.databinding.ActivityCheckoutBinding
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel
import com.ramza.kantinkampus.viewmodel.CartViewModel
import com.ramza.kantinkampus.viewmodel.OrderViewModel

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private val cartViewModel: CartViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupListeners()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnBackCheckout.setOnClickListener { finish() }

        val cartList = cartViewModel.cartItems.value.orEmpty()
        if (cartList.isEmpty()) {
            Toast.makeText(this, "Keranjang belanja kosong", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val orderItems = cartList.map {
            OrderItem(
                menuId = it.menu.menuId,
                menuName = it.menu.name,
                priceAtOrder = it.menu.price,
                quantity = it.quantity,
                subtotal = it.subtotal,
                imageUrl = it.menu.imageUrl
            )
        }

        binding.rvCheckoutItems.adapter = OrderItemAdapter(orderItems)

        val total = orderItems.sumOf { it.subtotal }
        binding.tvCheckoutTotal.text = CurrencyUtils.formatRupiah(total)
    }

    private fun setupListeners() {
        binding.btnCreateOrder.setOnClickListener {
            val cartList = cartViewModel.cartItems.value.orEmpty()
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Keranjang belanja kosong", Toast.LENGTH_SHORT).show()
                finish()
                return@setOnClickListener
            }

            val user = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
            val userId = user?.uid.orEmpty()
            val userName = user?.name ?: "Mahasiswa"

            val orderItems = cartList.map {
                OrderItem(
                    menuId = it.menu.menuId,
                    menuName = it.menu.name,
                    priceAtOrder = it.menu.price,
                    quantity = it.quantity,
                    subtotal = it.subtotal,
                    imageUrl = it.menu.imageUrl
                )
            }

            val total = orderItems.sumOf { it.subtotal }
            val note = binding.etCheckoutNotes.text?.toString()?.trim().orEmpty()

            val newOrder = Order(
                orderId = "",
                userId = userId,
                userName = userName,
                items = orderItems,
                totalPrice = total,
                paymentMethod = Order.PAYMENT_CASH,
                note = note,
                status = Order.STATUS_MENUNGGU,
                createdAt = System.currentTimeMillis()
            )

            orderViewModel.createOrder(newOrder)
        }
    }

    private fun observeViewModel() {
        orderViewModel.createOrderState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    binding.btnCreateOrder.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnCreateOrder.isEnabled = true
                    val createdOrder = res.data
                    val orderId = createdOrder?.orderId ?: ""

                    MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.order_success_title))
                        .setMessage(getString(R.string.order_success_msg, orderId))
                        .setPositiveButton(getString(R.string.view_order_history)) { _, _ ->
                            finish()
                        }
                        .setCancelable(false)
                        .show()
                }
                is Resource.Error -> {
                    binding.btnCreateOrder.isEnabled = true
                    Toast.makeText(this, res.message ?: "Gagal membuat pesanan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
