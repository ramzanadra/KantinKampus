package com.ramza.kantinkampus.ui.cart

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.CartAdapter
import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.databinding.FragmentCartBinding
import com.ramza.kantinkampus.ui.checkout.CheckoutActivity
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.viewmodel.CartViewModel

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val cartViewModel: CartViewModel by activityViewModels()
    private lateinit var cartAdapter: CartAdapter
    private var isOpeningCheckout = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeCart()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            items = emptyList(),
            onQuantityChanged = { menuId, newQty ->
                cartViewModel.updateQuantity(menuId, newQty)
            },
            onItemDeleted = { item ->
                showDeleteDialog(item)
            }
        )
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun setupListeners() {
        binding.btnClearCart.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.dialog_clear_cart_title))
                .setMessage(getString(R.string.dialog_clear_cart_msg))
                .setPositiveButton(getString(R.string.btn_delete)) { _, _ ->
                    cartViewModel.clearCart()
                }
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show()
        }

        binding.btnCheckout.setOnClickListener {
            if (isOpeningCheckout) return@setOnClickListener
            val items = cartViewModel.cartItems.value.orEmpty()
            if (items.isNotEmpty()) {
                isOpeningCheckout = true
                startActivity(Intent(requireContext(), CheckoutActivity::class.java))
            } else {
                Snackbar.make(binding.root, getString(R.string.error_empty_cart_checkout), Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.includeEmptyCart.btnEmptyAction.setOnClickListener {
            (activity as? MainActivity)?.switchTab(R.id.navigation_catalog)
        }
    }

    private fun showDeleteDialog(item: CartItem) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_delete_item_title))
            .setMessage(getString(R.string.dialog_delete_item_msg, item.menu.name))
            .setPositiveButton(getString(R.string.btn_delete)) { _, _ ->
                cartViewModel.removeFromCart(item.menu.menuId)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun observeCart() {
        cartViewModel.cartItems.observe(viewLifecycleOwner) { items ->
            if (items.isNullOrEmpty()) {
                binding.rvCartItems.visibility = View.GONE
                binding.cardCartSummary.visibility = View.GONE
                binding.btnClearCart.visibility = View.GONE
                binding.includeEmptyCart.layoutEmpty.visibility = View.VISIBLE
                binding.includeEmptyCart.tvEmptyTitle.text = getString(R.string.empty_cart)
                binding.includeEmptyCart.tvEmptyDescription.text = getString(R.string.empty_cart_desc)
                binding.includeEmptyCart.btnEmptyAction.visibility = View.VISIBLE
            } else {
                binding.includeEmptyCart.layoutEmpty.visibility = View.GONE
                binding.rvCartItems.visibility = View.VISIBLE
                binding.cardCartSummary.visibility = View.VISIBLE
                binding.btnClearCart.visibility = View.VISIBLE
                cartAdapter.updateData(items)

                val total = items.sumOf { it.subtotal }
                binding.tvCartTotalPrice.text = CurrencyUtils.formatRupiah(total)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningCheckout = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
