package com.mypuskeswan.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.View.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.mypuskeswan.app.MainActivity
import com.mypuskeswan.app.R
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.data.SessionManager
import com.mypuskeswan.app.data.dto.LoginRequest
import com.mypuskeswan.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Check if already logged in (cookie + session)
        checkExistingSession()

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }
    }

    private fun checkExistingSession() {
        lifecycleScope.launch {
            session.isLoggedIn.collect { loggedIn ->
                if (loggedIn) {
                    // Verify session is still valid via API
                    try {
                        RetrofitClient.instance.getMe()
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                        return@collect
                    } catch (_: Exception) {
                        // Session expired — clear and show login
                        session.clearSession()
                    }
                }
            }
        }
    }

    private fun attemptLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Snackbar.make(binding.root, "Isi username dan password", Snackbar.LENGTH_SHORT).show()
            return
        }

        // Show loading
        binding.btnLogin.text = getString(R.string.login_loading)
        binding.btnLogin.isEnabled = false
        binding.progressBar.visibility = VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.login(LoginRequest(username, password))
                if (response.success && response.user != null) {
                    session.saveSession(response.user)
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    showError(response.message ?: getString(R.string.login_error))
                }
            } catch (_: Exception) {
                showError("Tidak bisa terhubung ke server. Periksa koneksi internet.")
            }
        }
    }

    private fun showError(message: String) {
        binding.btnLogin.text = getString(R.string.btn_login)
        binding.btnLogin.isEnabled = true
        binding.progressBar.visibility = GONE
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}
