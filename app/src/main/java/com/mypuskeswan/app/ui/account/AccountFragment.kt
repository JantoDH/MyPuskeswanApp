package com.mypuskeswan.app.ui.account

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.mypuskeswan.app.R
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.data.SessionManager
import com.mypuskeswan.app.databinding.FragmentAccountBinding
import com.mypuskeswan.app.ui.login.LoginActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AccountFragment : Fragment() {

    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        loadUserInfo()
        setupLogout()
    }

    private fun loadUserInfo() {
        lifecycleScope.launch {
            val name = session.name.first()
            val username = session.username.first()
            val role = session.role.first()

            binding.tvUserName.text = name.ifEmpty { "Pengguna" }
            binding.tvUsername.text = "@$username"
            binding.tvRole.text = when (role) {
                "admin" -> "Administrator"
                "viewer" -> "Viewer (Read Only)"
                else -> role
            }

            // Also try to get fresh data from API
            try {
                val me = RetrofitClient.instance.getMe()
                binding.tvUserName.text = me.name
                binding.tvUsername.text = "@${me.username}"
                binding.tvRole.text = when (me.role) {
                    "admin" -> "Administrator"
                    "viewer" -> "Viewer (Read Only)"
                    else -> me.role
                }
            } catch (_: Exception) { }
        }
    }

    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            binding.btnLogout.isEnabled = false
            binding.btnLogout.text = "Keluar…"

            lifecycleScope.launch {
                try {
                    RetrofitClient.instance.logout()
                } catch (_: Exception) { }

                session.clearSession()

                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
