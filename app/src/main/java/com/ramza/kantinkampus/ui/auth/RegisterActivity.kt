package com.ramza.kantinkampus.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.User
import com.ramza.kantinkampus.databinding.ActivityRegisterBinding
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true, includeIme = true)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnBackRegister.setOnClickListener { finish() }

        binding.tvGoToLogin.setOnClickListener { finish() }

        binding.btnRegister.setOnClickListener {
            if (isSubmitting) return@setOnClickListener
            val name = binding.etFullName.text?.toString()?.trim().orEmpty()
            val email = binding.etRegEmail.text?.toString()?.trim().orEmpty()
            val pass = binding.etRegPassword.text?.toString()?.trim().orEmpty()
            val confirmPass = binding.etConfirmPassword.text?.toString()?.trim().orEmpty()

            if (validate(name, email, pass, confirmPass)) {
                val role = if (email.contains("admin", ignoreCase = true)) User.ROLE_ADMIN else User.ROLE_USER
                authViewModel.register(name, email, pass, role)
            }
        }
    }

    private fun validate(name: String, email: String, pass: String, confirmPass: String): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            binding.tilFullName.error = getString(R.string.error_empty_field)
            isValid = false
        } else {
            binding.tilFullName.error = null
        }

        if (email.isEmpty()) {
            binding.tilRegEmail.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilRegEmail.error = getString(R.string.error_invalid_email)
            isValid = false
        } else {
            binding.tilRegEmail.error = null
        }

        if (pass.isEmpty()) {
            binding.tilRegPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (pass.length < 6) {
            binding.tilRegPassword.error = getString(R.string.error_password_too_short)
            isValid = false
        } else {
            binding.tilRegPassword.error = null
        }

        if (confirmPass.isEmpty()) {
            binding.tilConfirmPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (pass != confirmPass) {
            binding.tilConfirmPassword.error = getString(R.string.error_password_mismatch)
            isValid = false
        } else {
            binding.tilConfirmPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        authViewModel.registerState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    isSubmitting = true
                    binding.progressBarRegister.visibility = View.VISIBLE
                    binding.btnRegister.isEnabled = false
                }
                is Resource.Success -> {
                    isSubmitting = false
                    binding.progressBarRegister.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(this, getString(R.string.success_register), Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> {
                    isSubmitting = false
                    binding.progressBarRegister.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Snackbar.make(binding.root, resource.message ?: getString(R.string.error_register_failed), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }
}
