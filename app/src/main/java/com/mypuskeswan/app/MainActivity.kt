package com.mypuskeswan.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.databinding.ActivityMainBinding
import com.mypuskeswan.app.ui.account.AccountFragment
import com.mypuskeswan.app.ui.data.DataFragment
import com.mypuskeswan.app.ui.home.HomeFragment
import com.mypuskeswan.app.ui.input.InputFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNav()

        if (savedInstanceState == null) {
            switchFragment(HomeFragment(), R.string.title_beranda)
        }

        // Verify session is still valid
        checkSession()
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    switchFragment(HomeFragment(), R.string.title_beranda)
                    true
                }
                R.id.nav_data -> {
                    switchFragment(DataFragment(), R.string.title_data)
                    true
                }
                R.id.nav_input -> {
                    switchFragment(InputFragment(), R.string.title_input)
                    true
                }
                R.id.nav_akun -> {
                    switchFragment(AccountFragment(), R.string.title_akun)
                    true
                }
                else -> false
            }
        }

        // Disable shifting/relabeling for 4-item bar (Material3 handles nicely)
        binding.bottomNav.labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_LABELED
    }

    private fun switchFragment(fragment: Fragment, titleRes: Int) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        supportActionBar?.title = getString(titleRes)
    }

    private fun checkSession() {
        lifecycleScope.launch {
            try {
                RetrofitClient.instance.getMe()
                // Session valid — we're good
            } catch (_: Exception) {
                // Session expired — go back to login
                finish()
            }
        }
    }
}
