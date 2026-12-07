package com.ramza.kantinkampus.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.databinding.ActivityEditProfileBinding
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.viewmodel.AuthViewModel

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var isSaving = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true, includeIme = true)

        val user = authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser()
        binding.etEditName.setText(user?.name.orEmpty())

        binding.btnBackEditProfile.setOnClickListener { finish() }

        binding.btnSaveProfile.setOnClickListener {
            if (isSaving) return@setOnClickListener
            val newName = binding.etEditName.text?.toString()?.trim().orEmpty()
            if (newName.isEmpty()) {
                binding.tilEditName.error = getString(R.string.error_empty_field)
            } else {
                binding.tilEditName.error = null
                isSaving = true
                binding.btnSaveProfile.isEnabled = false
                binding.btnSaveProfile.text = getString(R.string.saving_label)
                binding.progressBarEditProfile.visibility = View.VISIBLE
                authViewModel.updateProfile(newName) { success ->
                    isSaving = false
                    binding.btnSaveProfile.isEnabled = true
                    binding.btnSaveProfile.text = "Simpan Perubahan"
                    binding.progressBarEditProfile.visibility = View.GONE
                    if (success) {
                        Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
