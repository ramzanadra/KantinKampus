package com.ramza.kantinkampus.ui.catalog

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.CategoryAdapter
import com.ramza.kantinkampus.adapter.MenuAdapter
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.DialogFilterCatalogBinding
import com.ramza.kantinkampus.databinding.FragmentCatalogBinding
import com.ramza.kantinkampus.ui.detail.DetailMenuActivity
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.utils.CurrencyUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.CartViewModel
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    private val menuViewModel: MenuViewModel by activityViewModels()
    private val cartViewModel: CartViewModel by activityViewModels()

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var menuAdapter: MenuAdapter

    private var currentCategory: String = MenuItem.CATEGORY_ALL
    private var currentQuery: String = ""
    private var currentMinPrice: Double? = null
    private var currentMaxPrice: Double? = null
    private var currentSortBy: String? = null
    private var isOpeningDetail = false
    private var filterDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCategories()
        setupMenusRecyclerView()
        setupSearch()
        setupFilterButton()
        observeViewModel()

        loadCatalog()
    }

    private fun setupCategories() {
        categoryAdapter = CategoryAdapter(MenuItem.ALL_CATEGORIES) { selectedCategory ->
            currentCategory = selectedCategory
            loadCatalog()
        }
        binding.rvCatalogCategories.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvCatalogCategories.adapter = categoryAdapter
    }

    private fun setupMenusRecyclerView() {
        menuAdapter = MenuAdapter(
            onItemClick = { item ->
                if (isOpeningDetail) return@MenuAdapter
                isOpeningDetail = true
                val intent = Intent(requireContext(), DetailMenuActivity::class.java).apply {
                    putExtra(DetailMenuActivity.EXTRA_MENU_ID, item.menuId)
                }
                startActivity(intent)
            },
            onQuickAddClick = { item ->
                cartViewModel.addToCart(item, 1)
                Snackbar.make(binding.root, "${item.name} ditambahkan ke keranjang", Snackbar.LENGTH_SHORT)
                    .setAction("Keranjang") {
                        (activity as? MainActivity)?.switchTab(R.id.navigation_cart)
                    }
                    .show()
            }
        )
        binding.rvCatalogMenus.adapter = menuAdapter

        binding.includeErrorCatalog.btnRetry.setOnClickListener {
            loadCatalog()
        }
    }

    private fun setupSearch() {
        binding.etCatalogSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString()?.trim().orEmpty()
                loadCatalog()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilterButton() {
        binding.btnFilter.setOnClickListener {
            if (filterDialog?.isShowing == true) return@setOnClickListener
            showFilterDialog()
        }
    }

    private fun showFilterDialog() {
        val dialogBinding = DialogFilterCatalogBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()
        filterDialog = dialog

        if (currentMinPrice != null && currentMinPrice!! > 0) {
            dialogBinding.etMinPrice.setText(currentMinPrice!!.toInt().toString())
        }
        if (currentMaxPrice != null && currentMaxPrice!! > 0) {
            dialogBinding.etMaxPrice.setText(currentMaxPrice!!.toInt().toString())
        }

        when (currentSortBy) {
            "CHEAPEST" -> dialogBinding.rbSortCheapest.isChecked = true
            "EXPENSIVE" -> dialogBinding.rbSortExpensive.isChecked = true
            "NAME_AZ" -> dialogBinding.rbSortNameAz.isChecked = true
        }

        dialogBinding.btnResetFilter.setOnClickListener {
            currentMinPrice = null
            currentMaxPrice = null
            currentSortBy = null
            binding.tvActiveFilterInfo.visibility = View.GONE
            dialog.dismiss()
            loadCatalog()
        }

        dialogBinding.btnApplyFilter.setOnClickListener {
            val minStr = dialogBinding.etMinPrice.text?.toString()?.trim()
            val maxStr = dialogBinding.etMaxPrice.text?.toString()?.trim()

            val parsedMin = minStr?.toDoubleOrNull()
            val parsedMax = maxStr?.toDoubleOrNull()
            if (parsedMin != null && parsedMax != null && parsedMin > parsedMax) {
                dialogBinding.tilMinPrice.error = getString(R.string.error_invalid_price_range)
                return@setOnClickListener
            }
            dialogBinding.tilMinPrice.error = null

            currentMinPrice = parsedMin
            currentMaxPrice = parsedMax

            currentSortBy = when {
                dialogBinding.rbSortCheapest.isChecked -> "CHEAPEST"
                dialogBinding.rbSortExpensive.isChecked -> "EXPENSIVE"
                dialogBinding.rbSortNameAz.isChecked -> "NAME_AZ"
                else -> null
            }

            updateFilterBanner()
            dialog.dismiss()
            loadCatalog()
        }

        dialog.show()
    }

    private fun updateFilterBanner() {
        val filterParts = mutableListOf<String>()
        if (currentMinPrice != null && currentMinPrice!! > 0) {
            filterParts.add("Min: ${CurrencyUtils.formatRupiah(currentMinPrice!!)}")
        }
        if (currentMaxPrice != null && currentMaxPrice!! > 0) {
            filterParts.add("Maks: ${CurrencyUtils.formatRupiah(currentMaxPrice!!)}")
        }
        if (currentSortBy != null) {
            val sortLabel = when (currentSortBy) {
                "CHEAPEST" -> "Termurah"
                "EXPENSIVE" -> "Termahal"
                "NAME_AZ" -> "A-Z"
                else -> ""
            }
            filterParts.add("Urut: $sortLabel")
        }

        if (filterParts.isNotEmpty()) {
            binding.tvActiveFilterInfo.visibility = View.VISIBLE
            binding.tvActiveFilterInfo.text = "Filter Aktif: ${filterParts.joinToString(" | ")}"
        } else {
            binding.tvActiveFilterInfo.visibility = View.GONE
        }
    }

    fun selectCategory(category: String) {
        currentCategory = category
        if (isAdded) {
            categoryAdapter.setSelectedCategory(category)
            loadCatalog()
        }
    }

    private fun loadCatalog() {
        menuViewModel.loadMenus(
            category = currentCategory,
            searchQuery = currentQuery,
            minPrice = currentMinPrice,
            maxPrice = currentMaxPrice,
            sortBy = currentSortBy
        )
    }

    private fun observeViewModel() {
        menuViewModel.menusState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBarCatalog.visibility = View.VISIBLE
                    binding.rvCatalogMenus.visibility = View.GONE
                    binding.includeEmptyCatalog.layoutEmpty.visibility = View.GONE
                    binding.includeErrorCatalog.layoutError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarCatalog.visibility = View.GONE
                    val data = resource.data.orEmpty()
                    if (data.isEmpty()) {
                        binding.rvCatalogMenus.visibility = View.GONE
                        binding.includeEmptyCatalog.layoutEmpty.visibility = View.VISIBLE
                        if (currentQuery.isNotEmpty()) {
                            binding.includeEmptyCatalog.tvEmptyTitle.text = getString(R.string.empty_search)
                            binding.includeEmptyCatalog.tvEmptyDescription.text = getString(R.string.empty_search_desc)
                        } else {
                            binding.includeEmptyCatalog.tvEmptyTitle.text = getString(R.string.empty_catalog)
                            binding.includeEmptyCatalog.tvEmptyDescription.text = getString(R.string.empty_catalog_desc)
                        }
                    } else {
                        binding.includeEmptyCatalog.layoutEmpty.visibility = View.GONE
                        binding.rvCatalogMenus.visibility = View.VISIBLE
                        menuAdapter.submitList(data)
                    }
                    binding.includeErrorCatalog.layoutError.visibility = View.GONE
                }
                is Resource.Error -> {
                    binding.progressBarCatalog.visibility = View.GONE
                    binding.rvCatalogMenus.visibility = View.GONE
                    binding.includeEmptyCatalog.layoutEmpty.visibility = View.GONE
                    binding.includeErrorCatalog.layoutError.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningDetail = false
        loadCatalog()
    }

    override fun onDestroyView() {
        filterDialog?.dismiss()
        filterDialog = null
        super.onDestroyView()
        _binding = null
    }
}
