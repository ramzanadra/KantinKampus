package com.ramza.kantinkampus.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramza.kantinkampus.KantinKampusApp
import com.ramza.kantinkampus.R
import com.ramza.kantinkampus.data.model.User
import com.ramza.kantinkampus.databinding.FragmentProfileBinding
import com.ramza.kantinkampus.ui.admin.AdminMenuActivity
import com.ramza.kantinkampus.ui.admin.AdminOrdersActivity
import com.ramza.kantinkampus.ui.auth.LoginActivity
import com.ramza.kantinkampus.ui.maps.MapsActivity
import com.ramza.kantinkampus.viewmodel.AuthViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private var isOpeningScreen = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeUser()
    }

    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {
            if (isOpeningScreen) return@setOnClickListener
            isOpeningScreen = true
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.rowAdminMenu.setOnClickListener {
            if (isOpeningScreen) return@setOnClickListener
            isOpeningScreen = true
            startActivity(Intent(requireContext(), AdminMenuActivity::class.java))
        }

        binding.rowAdminOrders.setOnClickListener {
            if (isOpeningScreen) return@setOnClickListener
            isOpeningScreen = true
            startActivity(Intent(requireContext(), AdminOrdersActivity::class.java))
        }

        binding.rowProfileMap.setOnClickListener {
            if (isOpeningScreen) return@setOnClickListener
            isOpeningScreen = true
            startActivity(Intent(requireContext(), MapsActivity::class.java))
        }

        binding.rowSwitchRole.setOnClickListener {
            showRoleSwitchDialog()
        }

        binding.rowAbout.setOnClickListener {
            showAboutDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun observeUser() {
        authViewModel.userState.observe(viewLifecycleOwner) { user ->
            displayUserData(user ?: KantinKampusApp.prefHelper.getUser())
        }
    }

    private fun displayUserData(user: User?) {
        val name = user?.name?.ifEmpty { "Mahasiswa" } ?: "Mahasiswa"
        val email = user?.email?.ifEmpty { "mahasiswa@kampus.ac.id" } ?: "mahasiswa@kampus.ac.id"
        val isAdmin = user?.isAdmin == true

        binding.tvProfileName.text = name
        binding.tvProfileEmail.text = email

        if (isAdmin) {
            binding.tvProfileRoleBadge.text = getString(R.string.role_admin)
            binding.tvAdminHeader.visibility = View.VISIBLE
            binding.cardAdminFeatures.visibility = View.VISIBLE
        } else {
            binding.tvProfileRoleBadge.text = getString(R.string.role_user)
            binding.tvAdminHeader.visibility = View.GONE
            binding.cardAdminFeatures.visibility = View.GONE
        }
    }

    private fun showRoleSwitchDialog() {
        val roles = arrayOf("Mahasiswa (USER)", "Pengelola Kantin (ADMIN)")
        val currentIsAdmin = authViewModel.getCurrentUser()?.isAdmin == true
        val currentIdx = if (currentIsAdmin) 1 else 0

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.switch_role_label))
            .setSingleChoiceItems(roles, currentIdx) { dialog, which ->
                val newRole = if (which == 1) User.ROLE_ADMIN else User.ROLE_USER
                authViewModel.switchRoleForDemo(newRole)
                Toast.makeText(requireContext(), "Peran diubah ke: ${roles[which]}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun showAboutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.about_title))
            .setMessage(getString(R.string.about_content))
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.dialog_logout_title))
            .setMessage(getString(R.string.dialog_logout_msg))
            .setPositiveButton(getString(R.string.btn_logout)) { _, _ ->
                authViewModel.logout()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                activity?.finish()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        isOpeningScreen = false
        displayUserData(authViewModel.getCurrentUser() ?: KantinKampusApp.prefHelper.getUser())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
