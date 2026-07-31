package com.mypuskeswan.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadOverview()
        setupYearFilter()
    }

    private fun setupYearFilter() {
        binding.swipeRefresh.setOnRefreshListener {
            loadOverview()
        }
    }

    private fun loadOverview() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            try {
                val overview = RetrofitClient.instance.getOverview()
                val vaksinasi = RetrofitClient.instance.getVaksinasiOverview()

                // Pelayanan stats
                binding.tvTotalRecords.text = formatNumber(overview.totalRecords)
                binding.tvTotalSakit.text = formatNumber(overview.totalSakit)
                binding.tvSpesies.text = overview.nSpesies.toString()
                binding.tvDiagnosis.text = overview.nDiagnosis.toString()
                binding.tvKecamatan.text = overview.nKecamatan.toString()
                binding.tvDesa.text = overview.nDesa.toString()
                binding.tvYearLabel.text = overview.yearLabel

                // Vaksinasi stats
                binding.tvVaksinKegiatan.text = vaksinasi.totalKegiatan.toString()
                binding.tvVaksinEkor.text = formatNumber(vaksinasi.totalEkor)
                binding.tvVaksinJenis.text = vaksinasi.nJenisVaksin.toString()

                // Years breakdown
                val yearsText = overview.years.entries
                    .sortedByDescending { it.key }
                    .joinToString("  •  ") { "${it.key}: ${it.value}" }
                binding.tvYearsBreakdown.text = yearsText

                binding.contentLayout.visibility = View.VISIBLE
                binding.errorLayout.visibility = View.GONE
            } catch (_: Exception) {
                binding.contentLayout.visibility = View.GONE
                binding.errorLayout.visibility = View.VISIBLE
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun formatNumber(n: Int): String {
        return String.format("%,d", n).replace(",", ".")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
