package com.ramza.kantinkampus.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.adapter.AdminMenuAdapter
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.ActivityAdminMenuBinding
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class AdminMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMenuBinding
    private val menuViewModel: MenuViewModel by viewModels()
    private lateinit var adminAdapter: AdminMenuAdapter
    private var isDeleting = false
    private var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = false)
        InsetUtils.applySystemBarsPadding(binding.rvAdminMenus, applyTop = false, applyBottom = true)
        InsetUtils.applyBottomMarginForNavBar(binding.fabAddMenu)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        observeViewModel()

        menuViewModel.loadMenus()
    }

    private fun setupToolbar() {
        binding.btnBackAdminMenu.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adminAdapter = AdminMenuAdapter(
            items = emptyList(),
            onEditClick = { item ->
                if (isNavigating) return@AdminMenuAdapter
                isNavigating = true
                val intent = Intent(this, AddEditMenuActivity::class.java).apply {
                    putExtra(AddEditMenuActivity.EXTRA_MENU_ID, item.menuId)
                }
                startActivity(intent)
            },
            onDeleteClick = { item ->
                showDeleteConfirmationDialog(item)
            },
            onAvailabilityToggle = { item, isAvailable ->
                menuViewModel.toggleAvailability(item.menuId, isAvailable) { res ->
                    if (res is Resource.Success) {
                        Toast.makeText(this, "${item.name}: ketersediaan diperbarui", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this,
                            res.message ?: getString(R.string.error_toggle_availability_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                        menuViewModel.loadMenus()
                    }
                }
            }
        )
        binding.rvAdminMenus.adapter = adminAdapter
    }

    private fun setupListeners() {
        binding.fabAddMenu.setOnClickListener {
            if (isNavigating) return@setOnClickListener
            isNavigating = true
            startActivity(Intent(this, AddEditMenuActivity::class.java))
        }
    }

    private fun showDeleteConfirmationDialog(item: MenuItem) {
        if (isDeleting) return
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_delete_menu_title))
            .setMessage(getString(R.string.dialog_delete_menu_msg, item.name))
            .setPositiveButton(getString(R.string.btn_delete)) { _, _ ->
                if (isDeleting) return@setPositiveButton
                isDeleting = true
                menuViewModel.deleteMenu(item.menuId)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun observeViewModel() {
        menuViewModel.deleteMenuState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    isDeleting = true
                    binding.progressBarAdmin.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    isDeleting = false
                    binding.progressBarAdmin.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.delete_menu_success), Toast.LENGTH_SHORT).show()
                    menuViewModel.loadMenus()
                }
                is Resource.Error -> {
                    isDeleting = false
                    binding.progressBarAdmin.visibility = View.GONE
                    Toast.makeText(
                        this,
                        res.message ?: getString(R.string.error_delete_menu_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        menuViewModel.menusState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    binding.progressBarAdmin.visibility = View.VISIBLE
                    binding.rvAdminMenus.visibility = View.GONE
                    binding.includeEmptyAdmin.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarAdmin.visibility = View.GONE
                    val data = res.data.orEmpty()
                    if (data.isEmpty()) {
                        binding.rvAdminMenus.visibility = View.GONE
                        binding.includeEmptyAdmin.layoutEmpty.visibility = View.VISIBLE
                        binding.includeEmptyAdmin.tvEmptyTitle.text = getString(R.string.empty_catalog)
                        binding.includeEmptyAdmin.tvEmptyDescription.text = "Belum ada menu yang dibuat."
                    } else {
                        binding.includeEmptyAdmin.layoutEmpty.visibility = View.GONE
                        binding.rvAdminMenus.visibility = View.VISIBLE
                        adminAdapter.updateData(data)
                    }
                }
                is Resource.Error -> {
                    binding.progressBarAdmin.visibility = View.GONE
                    binding.rvAdminMenus.visibility = View.GONE
                    binding.includeEmptyAdmin.layoutEmpty.visibility = View.VISIBLE
                    binding.includeEmptyAdmin.tvEmptyTitle.text = getString(R.string.error_loading_data)
                    binding.includeEmptyAdmin.tvEmptyDescription.text =
                        res.message ?: getString(R.string.error_load_menus_failed)
                    Toast.makeText(
                        this,
                        res.message ?: getString(R.string.error_load_menus_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isNavigating = false
        menuViewModel.loadMenus()
    }
}
