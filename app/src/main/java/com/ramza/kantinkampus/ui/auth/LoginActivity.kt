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
import com.ramza.kantinkampus.databinding.ActivityLoginBinding
import com.ramza.kantinkampus.ui.main.MainActivity
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true, includeIme = true)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            if (isSubmitting) return@setOnClickListener
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val pass = binding.etPassword.text?.toString()?.trim().orEmpty()

            if (validate(email, pass)) {
                isSubmitting = true
                authViewModel.login(email, pass)
            }
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Quick demo shortcuts for UAS evaluation
        binding.btnQuickStudent.setOnClickListener {
            if (isSubmitting) return@setOnClickListener
            isSubmitting = true
            binding.etEmail.setText("ramza@mahasiswa.ac.id")
            binding.etPassword.setText("123456")
            authViewModel.login("ramza@mahasiswa.ac.id", "123456")
        }

        binding.btnQuickAdmin.setOnClickListener {
            if (isSubmitting) return@setOnClickListener
            isSubmitting = true
            binding.etEmail.setText("admin@kantinkampus.com")
            binding.etPassword.setText("123456")
            authViewModel.login("admin@kantinkampus.com", "123456")
        }
    }

    private fun validate(email: String, pass: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.error_invalid_email)
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (pass.isEmpty()) {
            binding.tilPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (pass.length < 6) {
            binding.tilPassword.error = getString(R.string.error_password_too_short)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        authViewModel.loginState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    isSubmitting = true
                    binding.progressBarLogin.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.btnQuickStudent.isEnabled = false
                    binding.btnQuickAdmin.isEnabled = false
                }
                is Resource.Success -> {
                    isSubmitting = false
                    binding.progressBarLogin.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnQuickStudent.isEnabled = true
                    binding.btnQuickAdmin.isEnabled = true
                    Toast.makeText(this, getString(R.string.success_login), Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> {
                    isSubmitting = false
                    binding.progressBarLogin.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnQuickStudent.isEnabled = true
                    binding.btnQuickAdmin.isEnabled = true
                    Snackbar.make(binding.root, resource.message ?: getString(R.string.error_login_failed), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }
}
