package com.ramza.kantinkampus.ui.admin

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.databinding.ActivityAddEditMenuBinding
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.utils.SeedData
import com.ramza.kantinkampus.viewmodel.MenuViewModel

class AddEditMenuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MENU_ID = "extra_menu_id"
    }

    private lateinit var binding: ActivityAddEditMenuBinding
    private val menuViewModel: MenuViewModel by viewModels()

    private var editingMenuId: String = ""
    private var selectedImageUri: Uri? = null
    private var currentImageUrl: String = ""
    private var isSaving = false

    private val categories = listOf(
        MenuItem.CATEGORY_MAKANAN,
        MenuItem.CATEGORY_MINUMAN,
        MenuItem.CATEGORY_SNACK,
        MenuItem.CATEGORY_PAKET
    )

    private val photoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                currentImageUrl = uri.toString()
                Glide.with(this)
                    .load(uri)
                    .centerCrop()
                    .into(binding.ivAddEditPreview)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true, includeIme = true)

        editingMenuId = intent.getStringExtra(EXTRA_MENU_ID).orEmpty()

        setupToolbar()
        setupDropdowns()
        setupListeners()
        observeViewModel()

        if (editingMenuId.isNotEmpty()) {
            binding.tvAddEditTitle.text = "Edit Menu Kantin"
            menuViewModel.loadMenuById(editingMenuId)
        } else {
            binding.tvAddEditTitle.text = getString(R.string.btn_add_menu)
        }
    }

    private fun setupToolbar() {
        binding.btnBackAddEdit.setOnClickListener { finish() }
    }

    private fun setupDropdowns() {
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvAddEditCategory.setAdapter(categoryAdapter)
        binding.actvAddEditCategory.setText(categories[0], false)

        val outletNames = SeedData.outlets.map { it.name }
        val outletAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, outletNames)
        binding.actvAddEditOutlet.setAdapter(outletAdapter)
        binding.actvAddEditOutlet.setText(outletNames[0], false)
    }

    private fun setupListeners() {
        binding.btnPickImage.setOnClickListener {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.btnSaveAddEditMenu.setOnClickListener {
            if (isSaving) return@setOnClickListener
            val name = binding.etAddEditName.text?.toString()?.trim().orEmpty()
            val priceStr = binding.etAddEditPrice.text?.toString()?.trim().orEmpty()
            val category = binding.actvAddEditCategory.text?.toString()?.trim().orEmpty()
            val outletName = binding.actvAddEditOutlet.text?.toString()?.trim().orEmpty()
            val desc = binding.etAddEditDesc.text?.toString()?.trim().orEmpty()
            val isAvailable = binding.switchAddEditAvailable.isChecked

            if (validate(name, priceStr, category, outletName, desc)) {
                isSaving = true
                binding.btnSaveAddEditMenu.isEnabled = false
                val price = priceStr.toDouble()
                val matchedOutlet = SeedData.outlets.find { it.name == outletName }
                val outletId = matchedOutlet?.outletId ?: "outlet_01"

                val photoUrl = if (currentImageUrl.isNotEmpty()) {
                    currentImageUrl
                } else {
                    "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&q=80"
                }

                val menuItem = MenuItem(
                    menuId = editingMenuId,
                    name = name,
                    description = desc,
                    price = price,
                    category = category,
                    imageUrl = photoUrl,
                    outletId = outletId,
                    outletName = outletName,
                    available = isAvailable
                )

                menuViewModel.saveMenu(menuItem)
            }
        }
    }

    private fun validate(name: String, priceStr: String, category: String, outlet: String, desc: String): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            binding.tilAddEditName.error = getString(R.string.error_empty_field)
            isValid = false
        } else {
            binding.tilAddEditName.error = null
        }

        val price = priceStr.toDoubleOrNull()
        if (priceStr.isEmpty() || price == null || price <= 0) {
            binding.tilAddEditPrice.error = "Masukkan harga valid (angka positif)"
            isValid = false
        } else {
            binding.tilAddEditPrice.error = null
        }

        if (category.isEmpty()) {
            binding.tilAddEditCategory.error = getString(R.string.error_select_category)
            isValid = false
        } else {
            binding.tilAddEditCategory.error = null
        }

        if (outlet.isEmpty()) {
            binding.tilAddEditOutlet.error = getString(R.string.error_select_outlet)
            isValid = false
        } else {
            binding.tilAddEditOutlet.error = null
        }

        if (desc.isEmpty()) {
            binding.tilAddEditDesc.error = getString(R.string.error_empty_field)
            isValid = false
        } else {
            binding.tilAddEditDesc.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        menuViewModel.detailMenuState.observe(this) { res ->
            if (res is Resource.Success && res.data != null) {
                val item = res.data
                binding.etAddEditName.setText(item.name)
                binding.etAddEditPrice.setText(item.price.toInt().toString())
                binding.actvAddEditCategory.setText(item.category, false)
                binding.actvAddEditOutlet.setText(item.outletName.ifEmpty { SeedData.outlets[0].name }, false)
                binding.etAddEditDesc.setText(item.description)
                binding.switchAddEditAvailable.isChecked = item.available

                currentImageUrl = item.imageUrl
                Glide.with(this)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_canteen_logo)
                    .error(R.drawable.ic_canteen_logo)
                    .centerCrop()
                    .into(binding.ivAddEditPreview)
            }
        }

        menuViewModel.saveMenuState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    isSaving = true
                    binding.progressBarAddEdit.visibility = View.VISIBLE
                    binding.btnSaveAddEditMenu.isEnabled = false
                }
                is Resource.Success -> {
                    isSaving = false
                    binding.progressBarAddEdit.visibility = View.GONE
                    binding.btnSaveAddEditMenu.isEnabled = true
                    Toast.makeText(this, getString(R.string.save_menu_success), Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    isSaving = false
                    binding.progressBarAddEdit.visibility = View.GONE
                    binding.btnSaveAddEditMenu.isEnabled = true
                    Toast.makeText(this, res.message ?: "Gagal menyimpan menu", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
