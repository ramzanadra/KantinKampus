package com.ramza.kantinkampus.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.CategoryAdapter
import com.ramza.kantinkampus.adapter.MenuAdapter
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.FragmentHomeBinding
import com.ramza.kantinkampus.ui.detail.DetailMenuActivity
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.ui.maps.MapsActivity
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel
import com.ramza.kantinkampus.viewmodel.CartViewModel
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private val menuViewModel: MenuViewModel by activityViewModels()
    private val cartViewModel: CartViewModel by activityViewModels()

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var menuAdapter: MenuAdapter
    private var isOpeningScreen = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupCategories()
        setupMenusRecyclerView()
        setupListeners()
        observeViewModel()

        menuViewModel.loadPopularMenus()
    }

    private fun setupGreeting() {
        val user = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
        val name = user?.name?.ifEmpty { "Mahasiswa" } ?: "Mahasiswa"
        binding.tvGreeting.text = getString(R.string.greeting_hello, name)
    }

    private fun setupCategories() {
        categoryAdapter = CategoryAdapter(MenuItem.ALL_CATEGORIES) { selectedCategory ->
            (activity as? MainActivity)?.openCatalogWithCategory(selectedCategory)
        }
        binding.rvHomeCategories.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvHomeCategories.adapter = categoryAdapter
    }

    private fun setupMenusRecyclerView() {
        menuAdapter = MenuAdapter(
            onItemClick = { item ->
                if (isOpeningScreen) return@MenuAdapter
                isOpeningScreen = true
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
        binding.rvHomeMenus.adapter = menuAdapter
    }

    private fun setupListeners() {
        binding.cardHomeSearch.setOnClickListener {
            (activity as? MainActivity)?.switchTab(R.id.navigation_catalog)
        }

        binding.tvViewAllPopular.setOnClickListener {
            (activity as? MainActivity)?.switchTab(R.id.navigation_catalog)
        }

        binding.cardMapShortcut.setOnClickListener {
            if (isOpeningScreen) return@setOnClickListener
            isOpeningScreen = true
            startActivity(Intent(requireContext(), MapsActivity::class.java))
        }

        binding.includeErrorHome.btnRetry.setOnClickListener {
            menuViewModel.loadPopularMenus()
        }
    }

    private fun observeViewModel() {
        authViewModel.userState.observe(viewLifecycleOwner) { user ->
            val name = user?.name?.ifEmpty { "Mahasiswa" } ?: "Mahasiswa"
            binding.tvGreeting.text = getString(R.string.greeting_hello, name)
        }

        menuViewModel.popularMenusState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBarHome.visibility = View.VISIBLE
                    binding.rvHomeMenus.visibility = View.GONE
                    binding.includeEmptyHome.layoutEmpty.visibility = View.GONE
                    binding.includeErrorHome.layoutError.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarHome.visibility = View.GONE
                    val data = resource.data.orEmpty()
                    if (data.isEmpty()) {
                        binding.rvHomeMenus.visibility = View.GONE
                        binding.includeEmptyHome.layoutEmpty.visibility = View.VISIBLE
                        binding.includeEmptyHome.tvEmptyTitle.text = getString(R.string.empty_catalog)
                        binding.includeEmptyHome.tvEmptyDescription.text = getString(R.string.empty_catalog_desc)
                    } else {
                        binding.includeEmptyHome.layoutEmpty.visibility = View.GONE
                        binding.rvHomeMenus.visibility = View.VISIBLE
                        menuAdapter.submitList(data)
                    }
                    binding.includeErrorHome.layoutError.visibility = View.GONE
                }
                is Resource.Error -> {
                    binding.progressBarHome.visibility = View.GONE
                    binding.rvHomeMenus.visibility = View.GONE
                    binding.includeEmptyHome.layoutEmpty.visibility = View.GONE
                    binding.includeErrorHome.layoutError.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isOpeningScreen = false
        setupGreeting()
        menuViewModel.loadPopularMenus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
