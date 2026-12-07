package com.ramza.kantinkampus.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.databinding.ActivityForgotPasswordBinding
import com.ramza.kantinkampus.utils.InsetUtils
import com.ramza.kantinkampus.utils.Resource
import com.ramza.kantinkampus.viewmodel.AuthViewModel

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetUtils.applySystemBarsPadding(binding.root, applyTop = true, applyBottom = true, includeIme = true)

        binding.btnBackForgot.setOnClickListener { finish() }

        binding.btnSendReset.setOnClickListener {
            if (isSubmitting) return@setOnClickListener
            val email = binding.etForgotEmail.text?.toString()?.trim().orEmpty()
            if (email.isEmpty()) {
                binding.tilForgotEmail.error = getString(R.string.error_empty_field)
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilForgotEmail.error = getString(R.string.error_invalid_email)
            } else {
                binding.tilForgotEmail.error = null
                isSubmitting = true
                authViewModel.sendPasswordReset(email)
            }
        }

        authViewModel.resetPasswordState.observe(this) { res ->
            when (res) {
                is Resource.Loading -> {
                    isSubmitting = true
                    binding.progressBarForgot.visibility = View.VISIBLE
                    binding.btnSendReset.isEnabled = false
                }
                is Resource.Success -> {
                    isSubmitting = false
                    binding.progressBarForgot.visibility = View.GONE
                    binding.btnSendReset.isEnabled = true
                    Toast.makeText(this, res.data ?: getString(R.string.success_reset_password), Toast.LENGTH_LONG).show()
                    finish()
                }
                is Resource.Error -> {
                    isSubmitting = false
                    binding.progressBarForgot.visibility = View.GONE
                    binding.btnSendReset.isEnabled = true
                    Snackbar.make(binding.root, res.message ?: "Gagal mengirim link reset", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }
}
