package com.ramza.kantinkampus.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.ActivityDetailMenuBinding
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.CartViewModel
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class DetailMenuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MENU_ID = "extra_menu_id"
    }

    private lateinit var binding: ActivityDetailMenuBinding
    private val menuViewModel: MenuViewModel by viewModels()
    private val cartViewModel: CartViewModel by viewModels()

    private var currentMenuItem: MenuItem? = null
    private var quantity: Int = 1
    private var isAdding = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        InsetUtils.applyTopMarginForStatusBar(binding.btnBackDetail)
        InsetUtils.applySystemBarsPadding(
            binding.layoutDetailBottomContent,
            applyTop = false,
            applyBottom = true
        )

        val menuId = intent.getStringExtra(EXTRA_MENU_ID).orEmpty()
        if (menuId.isEmpty()) {
            Toast.makeText(this, "Menu tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupListeners()
        observeViewModel()

        menuViewModel.loadMenuById(menuId)
    }

    private fun setupListeners() {
        binding.btnBackDetail.setOnClickListener { finish() }

        binding.btnDetailMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQuantityAndTotal()
            } else {
                Toast.makeText(this, getString(R.string.min_quantity_warning), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDetailPlus.setOnClickListener {
            quantity++
            updateQuantityAndTotal()
        }

        binding.btnAddToCart.setOnClickListener {
            if (isAdding) return@setOnClickListener
            val item = currentMenuItem
            if (item != null) {
                if (!item.available) {
                    Toast.makeText(this, getString(R.string.item_unavailable_warning), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                isAdding = true
                binding.btnAddToCart.isEnabled = false
                cartViewModel.addToCart(item, quantity)
                Toast.makeText(this, getString(R.string.added_to_cart_success), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun updateQuantityAndTotal() {
        binding.tvDetailQuantity.text = quantity.toString()
        val price = currentMenuItem?.price ?: 0.0
        val total = price * quantity
        binding.tvDetailSubtotal.text = CurrencyUtils.formatRupiah(total)
    }

    private fun observeViewModel() {
        menuViewModel.detailMenuState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    // detail loading
                }
                is Resource.Success -> {
                    val item = res.data
                    if (item != null) {
                        currentMenuItem = item
                        displayMenu(item)
                    } else {
                        Toast.makeText(this, "Menu tidak ditemukan", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this, res.message ?: "Gagal memuat menu", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun displayMenu(item: MenuItem) {
        binding.tvDetailName.text = item.name
        binding.tvDetailCategory.text = item.category
        binding.tvDetailPrice.text = CurrencyUtils.formatRupiah(item.price)
        binding.tvDetailOutlet.text = item.outletName.ifEmpty { "Kantin Kampus" }
        binding.tvDetailDesc.text = item.description

        if (item.available) {
            binding.tvDetailAvailability.text = getString(R.string.status_available)
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.primary))
            binding.tvDetailUnavailableReason.visibility = View.GONE
            binding.btnAddToCart.isEnabled = true
        } else {
            binding.tvDetailAvailability.text = getString(R.string.status_unavailable)
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.error))
            binding.tvDetailUnavailableReason.visibility = View.VISIBLE
            binding.btnAddToCart.isEnabled = false
        }

        Glide.with(this)
            .load(item.imageUrl)
            .placeholder(R.drawable.ic_canteen_logo)
            .error(R.drawable.ic_canteen_logo)
            .centerCrop()
            .into(binding.ivDetailPhoto)

        updateQuantityAndTotal()
    }
}
