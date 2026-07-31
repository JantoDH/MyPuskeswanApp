package com.mypuskeswan.app.ui.data

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.databinding.FragmentDataBinding
import kotlinx.coroutines.launch

class DataFragment : Fragment() {

    private var _binding: FragmentDataBinding? = null
    private val binding get() = _binding!!

    private val adapter = DataAdapter()
    private var currentPage = 1
    private var totalPages = 1
    private var isLoading = false

    // Filters
    private var selectedYear: String? = null
    private var selectedKecamatan: String? = null
    private var selectedSpesies: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilters()
        setupSwipeRefresh()

        loadData(1)
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Pagination — load more when scroll to bottom
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lm = rv.layoutManager as LinearLayoutManager
                val visibleItemCount = lm.childCount
                val totalItemCount = lm.itemCount
                val firstVisible = lm.findFirstVisibleItemPosition()

                if (!isLoading && currentPage < totalPages) {
                    if (visibleItemCount + firstVisible + 5 >= totalItemCount) {
                        loadData(currentPage + 1)
                    }
                }
            }
        })
    }

    private fun setupFilters() {
        // Year filter — load from overview
        lifecycleScope.launch {
            try {
                val overview = RetrofitClient.instance.getOverview()
                val years = listOf("Semua Tahun") + overview.years.keys.sortedDescending()
                val yearAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    years
                )
                binding.spinnerYear.setAdapter(yearAdapter)
                binding.spinnerYear.setOnItemClickListener { _, _, position, _ ->
                    selectedYear = if (position == 0) null else years[position]
                    loadData(1)
                }
            } catch (_: Exception) { }
        }

        // Kecamatan filter
        lifecycleScope.launch {
            try {
                val kecList = RetrofitClient.instance.getKecamatanList().data
                val kecAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    listOf("Semua Kecamatan") + kecList
                )
                binding.spinnerKecamatan.setAdapter(kecAdapter)
                binding.spinnerKecamatan.setOnItemClickListener { _, _, position, _ ->
                    selectedKecamatan = if (position == 0) null else kecList[position - 1]
                    loadData(1)
                }
            } catch (_: Exception) { }
        }

        // Spesies filter
        lifecycleScope.launch {
            try {
                val spList = RetrofitClient.instance.getSpesiesList().data
                    .filter { it.isNotBlank() && it != "-" }
                val spAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    listOf("Semua Spesies") + spList
                )
                binding.spinnerSpesies.setAdapter(spAdapter)
                binding.spinnerSpesies.setOnItemClickListener { _, _, position, _ ->
                    selectedSpesies = if (position == 0) null else spList[position - 1]
                    loadData(1)
                }
            } catch (_: Exception) { }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadData(1)
        }
    }

    private fun loadData(page: Int) {
        if (isLoading) return
        isLoading = true

        if (page == 1) {
            binding.swipeRefresh.isRefreshing = true
        } else {
            binding.loadMoreProgress.visibility = View.VISIBLE
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getDataTable(
                    page = page,
                    year = selectedYear,
                    kecamatan = selectedKecamatan,
                    spesies = selectedSpesies
                )

                if (page == 1) {
                    adapter.submitList(response.data)
                } else {
                    val currentList = adapter.currentList.toMutableList()
                    currentList.addAll(response.data)
                    adapter.submitList(currentList)
                }

                currentPage = response.page
                totalPages = response.totalPages

                // Update info
                binding.tvInfo.text = "Menampilkan ${adapter.itemCount} dari ${response.total} record"

                // Show/hide empty state
                binding.emptyLayout.visibility =
                    if (adapter.itemCount == 0) View.VISIBLE else View.GONE
            } catch (_: Exception) {
                if (page == 1) {
                    Snackbar.make(binding.root, "Gagal memuat data", Snackbar.LENGTH_SHORT).show()
                }
            }

            isLoading = false
            binding.swipeRefresh.isRefreshing = false
            binding.loadMoreProgress.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
