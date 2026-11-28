package com.ramza.kantinkampus.ui.main

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.databinding.ActivityMainBinding
import com.ramza.kantinkampus.ui.cart.CartFragment
import com.ramza.kantinkampus.ui.catalog.CatalogFragment
import com.ramza.kantinkampus.ui.home.HomeFragment
import com.ramza.kantinkampus.ui.orders.OrdersFragment
import com.ramza.kantinkampus.ui.profile.ProfileFragment
import com.ramza.kantinkampus.viewmodel.CartViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val cartViewModel: CartViewModel by viewModels()

    private val homeFragment = HomeFragment()
    private val catalogFragment = CatalogFragment()
    private val cartFragment = CartFragment()
    private val ordersFragment = OrdersFragment()
    private val profileFragment = ProfileFragment()

    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation(savedInstanceState)
        observeCartBadge()
    }

    private fun setupBottomNavigation(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.nav_host_fragment, profileFragment, "profile").hide(profileFragment)
                .add(R.id.nav_host_fragment, ordersFragment, "orders").hide(ordersFragment)
                .add(R.id.nav_host_fragment, cartFragment, "cart").hide(cartFragment)
                .add(R.id.nav_host_fragment, catalogFragment, "catalog").hide(catalogFragment)
                .add(R.id.nav_host_fragment, homeFragment, "home")
                .commit()
            activeFragment = homeFragment
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    switchFragment(homeFragment)
                    true
                }
                R.id.navigation_catalog -> {
                    switchFragment(catalogFragment)
                    true
                }
                R.id.navigation_cart -> {
                    switchFragment(cartFragment)
                    true
                }
                R.id.navigation_orders -> {
                    switchFragment(ordersFragment)
                    true
                }
                R.id.navigation_profile -> {
                    switchFragment(profileFragment)
                    true
                }
                else -> false
            }
        }
    }

    fun switchTab(menuItemId: Int) {
        binding.bottomNavigationView.selectedItemId = menuItemId
    }

    private fun switchFragment(target: Fragment) {
        if (activeFragment != target) {
            supportFragmentManager.beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit()
            activeFragment = target
        }
    }

    private fun observeCartBadge() {
        cartViewModel.cartItems.observe(this) { items ->
            val count = items.sumOf { it.quantity }
            val badge = binding.bottomNavigationView.getOrCreateBadge(R.id.navigation_cart)
            if (count > 0) {
                badge.isVisible = true
                badge.number = count
            } else {
                badge.isVisible = false
            }
        }
    }
}
