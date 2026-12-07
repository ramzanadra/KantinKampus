package com.ramza.kantinkampus.ui.checkout

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.OrderItemAdapter
import com.ramza.kantinkampus.data.model.Order
import com.ramza.kantinkampus.data.model.OrderItem
import com.ramza.kantinkampus.databinding.ActivityCheckoutBinding
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel
import com.ramza.kantinkampus.viewmodel.CartViewModel
import com.ramza.kantinkampus.viewmodel.OrderViewModel

class CheckoutActivity : AppCompatActivity() {

    companion object {
        private const val KEY_NOTES = "key_notes"
    }

    private lateinit var binding: ActivityCheckoutBinding
    private val cartViewModel: CartViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()

    private var isSubmitting = false
    private val selectedPaymentMethod: String = Order.PAYMENT_CASH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            val savedNotes = savedInstanceState.getString(KEY_NOTES)
            if (!savedNotes.isNullOrEmpty() && binding.etCheckoutNotes.text.isNullOrEmpty()) {
                binding.etCheckoutNotes.setText(savedNotes)
            }
        }

        applySystemBarAndImeInsets()
        setupUI()
        setupListeners()
        observeViewModel()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_NOTES, binding.etCheckoutNotes.text?.toString().orEmpty())
    }

    private fun applySystemBarAndImeInsets() {
        val initialContentTop = binding.layoutCheckoutContent.paddingTop
        val initialBottomPadding = binding.layoutCheckoutBottomContent.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomInset = maxOf(systemBars.bottom, ime.bottom)

            view.updatePadding(
                left = systemBars.left,
                right = systemBars.right
            )
            binding.layoutCheckoutContent.updatePadding(
                top = initialContentTop + systemBars.top
            )
            binding.layoutCheckoutBottomContent.updatePadding(
                bottom = initialBottomPadding + bottomInset
            )
            insets
        }
    }

    private fun setupUI() {
        binding.btnBackCheckout.setOnClickListener { finish() }

        val cartList = cartViewModel.cartItems.value.orEmpty()
        if (cartList.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_cart_checkout), Toast.LENGTH_SHORT).show()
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
            if (isSubmitting) return@setOnClickListener

            val cartList = cartViewModel.cartItems.value.orEmpty()
            if (cartList.isEmpty()) {
                showValidationError(getString(R.string.error_empty_cart_checkout))
                return@setOnClickListener
            }

            if (selectedPaymentMethod.isBlank()) {
                showValidationError(getString(R.string.error_select_payment_method))
                return@setOnClickListener
            }

            val user = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
            val userId = user?.uid.orEmpty()
            if (userId.isBlank()) {
                showValidationError(getString(R.string.error_invalid_user_session))
                return@setOnClickListener
            }
            val userName = user?.name?.ifBlank { getString(R.string.default_customer_name) }
                ?: getString(R.string.default_customer_name)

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
            if (total <= 0.0) {
                showValidationError(getString(R.string.error_empty_cart_checkout))
                return@setOnClickListener
            }

            binding.tvCheckoutValidationError.visibility = View.GONE
            val note = binding.etCheckoutNotes.text?.toString()?.trim().orEmpty()

            val newOrder = Order(
                orderId = "",
                userId = userId,
                userName = userName,
                items = orderItems,
                totalPrice = total,
                paymentMethod = selectedPaymentMethod,
                note = note,
                status = Order.STATUS_MENUNGGU,
                createdAt = System.currentTimeMillis()
            )

            isSubmitting = true
            setLoadingState(true)
            orderViewModel.createOrder(newOrder)
        }
    }

    private fun observeViewModel() {
        orderViewModel.createOrderState.observe(this) { res ->
            if (res == null) return@observe
            when (res) {
                is Resource.Loading -> {
                    isSubmitting = true
                    setLoadingState(true)
                }
                is Resource.Success -> {
                    isSubmitting = false
                    setLoadingState(false)
                    val orderId = res.data?.orderId.orEmpty()
                    cartViewModel.clearCart()
                    orderViewModel.clearCreateOrderState()
                    Toast.makeText(
                        applicationContext,
                        getString(R.string.order_success_msg, orderId),
                        Toast.LENGTH_LONG
                    ).show()
                    navigateToOrdersTab()
                }
                is Resource.Error -> {
                    isSubmitting = false
                    setLoadingState(false)
                    val errorMsg = res.message ?: getString(R.string.error_create_order_failed)
                    showValidationError(errorMsg)
                    orderViewModel.clearCreateOrderState()
                }
            }
        }
    }

    private fun setLoadingState(loading: Boolean) {
        binding.btnCreateOrder.isEnabled = !loading
        binding.btnCreateOrder.text = if (loading) {
            getString(R.string.order_processing)
        } else {
            getString(R.string.btn_create_order)
        }
        binding.progressBarCheckout.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showValidationError(message: String) {
        binding.tvCheckoutValidationError.text = message
        binding.tvCheckoutValidationError.visibility = View.VISIBLE
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.cardCheckoutBottom)
            .show()
    }

    private fun navigateToOrdersTab() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_TARGET_TAB, R.id.navigation_orders)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}
