package com.ramza.kantinkampus.ui.main

import android.content.Intent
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
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.viewmodel.CartViewModel

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }

    private lateinit var binding: ActivityMainBinding
    private val cartViewModel: CartViewModel by viewModels()

    private lateinit var homeFragment: HomeFragment
    private lateinit var catalogFragment: CatalogFragment
    private lateinit var cartFragment: CartFragment
    private lateinit var ordersFragment: OrdersFragment
    private lateinit var profileFragment: ProfileFragment

    private var activeFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        InsetUtils.applySystemBarsPadding(
            binding.navHostFragment,
            applyTop = true,
            applyBottom = false
        )

        setupBottomNavigation(savedInstanceState)
        observeCartBadge()
        handleTargetTabIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleTargetTabIntent(intent)
    }

    private fun handleTargetTabIntent(intent: Intent?) {
        val targetTab = intent?.getIntExtra(EXTRA_TARGET_TAB, -1) ?: -1
        if (targetTab != -1) {
            intent?.removeExtra(EXTRA_TARGET_TAB)
            switchTab(targetTab)
        }
    }

    private fun setupBottomNavigation(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            homeFragment = HomeFragment()
            catalogFragment = CatalogFragment()
            cartFragment = CartFragment()
            ordersFragment = OrdersFragment()
            profileFragment = ProfileFragment()

            supportFragmentManager.beginTransaction()
                .add(R.id.nav_host_fragment, profileFragment, "profile").hide(profileFragment)
                .add(R.id.nav_host_fragment, ordersFragment, "orders").hide(ordersFragment)
                .add(R.id.nav_host_fragment, cartFragment, "cart").hide(cartFragment)
                .add(R.id.nav_host_fragment, catalogFragment, "catalog").hide(catalogFragment)
                .add(R.id.nav_host_fragment, homeFragment, "home")
                .commit()
            activeFragment = homeFragment
        } else {
            homeFragment = (supportFragmentManager.findFragmentByTag("home") as? HomeFragment) ?: HomeFragment()
            catalogFragment = (supportFragmentManager.findFragmentByTag("catalog") as? CatalogFragment) ?: CatalogFragment()
            cartFragment = (supportFragmentManager.findFragmentByTag("cart") as? CartFragment) ?: CartFragment()
            ordersFragment = (supportFragmentManager.findFragmentByTag("orders") as? OrdersFragment) ?: OrdersFragment()
            profileFragment = (supportFragmentManager.findFragmentByTag("profile") as? ProfileFragment) ?: ProfileFragment()
            activeFragment = listOf(homeFragment, catalogFragment, cartFragment, ordersFragment, profileFragment)
                .firstOrNull { !it.isHidden } ?: homeFragment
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

    fun openCatalogWithCategory(category: String) {
        binding.bottomNavigationView.selectedItemId = R.id.navigation_catalog
        catalogFragment.selectCategory(category)
    }

    private fun switchFragment(target: Fragment) {
        val current = activeFragment
        if (current !== target) {
            val tx = supportFragmentManager.beginTransaction()
            if (current != null) tx.hide(current)
            tx.show(target).commit()
            activeFragment = target
            if (target === ordersFragment) {
                ordersFragment.refreshOrders()
            }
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
