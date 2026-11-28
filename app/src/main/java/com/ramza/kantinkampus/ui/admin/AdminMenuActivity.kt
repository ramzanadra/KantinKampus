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
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class AdminMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMenuBinding
    private val menuViewModel: MenuViewModel by viewModels()
    private lateinit var adminAdapter: AdminMenuAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
                val intent = Intent(this, AddEditMenuActivity::class.java).apply {
                    putExtra(AddEditMenuActivity.EXTRA_MENU_ID, item.menuId)
                }
                startActivity(intent)
            },
            onDeleteClick = { item ->
                showDeleteConfirmationDialog(item)
            },
            onAvailabilityToggle = { item, isAvailable ->
                menuViewModel.toggleAvailability(item.menuId, isAvailable) {
                    Toast.makeText(this, "${item.name}: ketersediaan diperbarui", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.rvAdminMenus.adapter = adminAdapter
    }

    private fun setupListeners() {
        binding.fabAddMenu.setOnClickListener {
            startActivity(Intent(this, AddEditMenuActivity::class.java))
        }
    }

    private fun showDeleteConfirmationDialog(item: MenuItem) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_delete_menu_title))
            .setMessage(getString(R.string.dialog_delete_menu_msg, item.name))
            .setPositiveButton(getString(R.string.btn_delete)) { _, _ ->
                menuViewModel.deleteMenu(item.menuId)
                Toast.makeText(this, getString(R.string.delete_menu_success), Toast.LENGTH_SHORT).show()
                menuViewModel.loadMenus()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun observeViewModel() {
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
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        menuViewModel.loadMenus()
    }
}
