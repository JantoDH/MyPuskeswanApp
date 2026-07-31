package com.mypuskeswan.app.ui.input

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.mypuskeswan.app.data.RetrofitClient
import com.mypuskeswan.app.data.dto.*
import com.mypuskeswan.app.databinding.FragmentInputBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class InputFragment : Fragment() {

    private var _binding: FragmentInputBinding? = null
    private val binding get() = _binding!!

    // Master data
    private var kecamatanList: List<String> = emptyList()
    private var spesiesList: List<String> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFormTabs()
        setupDatePickers()
        setupKelaminDropdown()
        loadMasterData()
        setupSubmitButtons()
    }

    private fun setupFormTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                when (tab.position) {
                    0 -> showForm(R.id.form_pelayanan)
                    1 -> showForm(R.id.form_vaksinasi)
                    2 -> showForm(R.id.form_kegiatan)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Default form
        showForm(R.id.form_pelayanan)
    }

    private fun showForm(formId: Int) {
        binding.formPelayanan.visibility = if (formId == R.id.form_pelayanan) View.VISIBLE else View.GONE
        binding.formVaksinasi.visibility = if (formId == R.id.form_vaksinasi) View.VISIBLE else View.GONE
        binding.formKegiatan.visibility = if (formId == R.id.form_kegiatan) View.VISIBLE else View.GONE
    }

    private fun setupDatePickers() {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(java.util.Date())

        // Set default tanggal = hari ini
        binding.etTanggalPelayanan.setText(today)
        binding.etTanggalVaksinasi.setText(today)
        binding.etTanggalKegiatan.setText(today)

        val openDatePicker = { editText: com.google.android.material.textfield.TextInputEditText ->
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val dateStr = String.format("%02d/%02d/%04d", day, month + 1, year)
                    editText.setText(dateStr)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etTanggalPelayanan.setOnClickListener { openDatePicker(binding.etTanggalPelayanan) }
        binding.etTanggalPelayanan.setOnClickListener { openDatePicker(binding.etTanggalPelayanan) }
        binding.etTanggalVaksinasi.setOnClickListener { openDatePicker(binding.etTanggalVaksinasi) }
        binding.etTanggalKegiatan.setOnClickListener { openDatePicker(binding.etTanggalKegiatan) }
    }

    private fun setupKelaminDropdown() {
        val kelaminOptions = listOf("Jantan", "Betina")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            kelaminOptions
        )
        binding.etKelamin.setAdapter(adapter)
    }

    private fun loadMasterData() {
        lifecycleScope.launch {
            try {
                kecamatanList = RetrofitClient.instance.getKecamatanList().data
                spesiesList = RetrofitClient.instance.getSpesiesList().data
                    .filter { it.isNotBlank() && it != "-" }

                // Pelayanan form dropdowns
                binding.etKecamatanPelayanan.setAdapter(
                    ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, kecamatanList)
                )
                binding.etSpesiesPelayanan.setAdapter(
                    ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, spesiesList)
                )

                // Vaksinasi form dropdowns
                binding.etKecamatanVaksinasi.setAdapter(
                    ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, kecamatanList)
                )
                binding.etSpesiesVaksinasi.setAdapter(
                    ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, spesiesList)
                )

            } catch (_: Exception) { }
        }
    }

    private fun setupSubmitButtons() {
        binding.btnSubmitPelayanan.setOnClickListener { submitPelayanan() }
        binding.btnSubmitVaksinasi.setOnClickListener { submitVaksinasi() }
        binding.btnSubmitKegiatan.setOnClickListener { submitKegiatan() }
    }

    private fun submitPelayanan() {
        val tanggal = binding.etTanggalPelayanan.text.toString().trim()
        val kecamatan = binding.etKecamatanPelayanan.text.toString().trim()
        val desa = binding.etDesaPelayanan.text.toString().trim()
        val pemilik = binding.etPemilik.text.toString().trim()
        val spesies = binding.etSpesiesPelayanan.text.toString().trim()
        val kelamin = binding.etKelamin.text.toString().trim()
        val umur = binding.etUmur.text.toString().trim()
        val diagnosis = binding.etDiagnosis.text.toString().trim()
        val gejala = binding.etGejala.text.toString().trim()
        val obat = binding.etObat.text.toString().trim()
        val sakit = binding.etJmlSakit.text.toString().trim().toIntOrNull() ?: 0
        val populasi = binding.etJmlPopulasi.text.toString().trim().toIntOrNull() ?: 0

        // Validate required fields
        val missing = mutableListOf<String>()
        if (tanggal.isEmpty()) missing.add("Tanggal")
        if (kecamatan.isEmpty()) missing.add("Kecamatan")
        if (desa.isEmpty()) missing.add("Desa")
        if (pemilik.isEmpty()) missing.add("Nama Pemilik")
        if (spesies.isEmpty()) missing.add("Spesies")
        if (diagnosis.isEmpty()) missing.add("Diagnosis")

        if (missing.isNotEmpty()) {
            Snackbar.make(binding.root, "Isi: ${missing.joinToString()}", Snackbar.LENGTH_LONG).show()
            return
        }

        setLoading(true, binding.btnSubmitPelayanan)
        lifecycleScope.launch {
            try {
                val request = SubmitPelayananRequest(
                    tanggal = tanggal,
                    kecamatan = kecamatan,
                    desa = desa,
                    namaPemilik = pemilik,
                    spesies = spesies,
                    jenisKelamin = kelamin,
                    umur = umur,
                    diagnosis = diagnosis,
                    gejala = gejala,
                    obatDosis = obat,
                    jmlSakit = sakit,
                    jmlPopulasi = populasi
                )
                val response = RetrofitClient.instance.submitPelayanan(request)
                if (response.success) {
                    Snackbar.make(binding.root, response.message ?: "Berhasil!", Snackbar.LENGTH_LONG).show()
                    clearPelayananForm()
                } else {
                    Snackbar.make(binding.root, response.message ?: "Gagal", Snackbar.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                Snackbar.make(binding.root, "Gagal terhubung ke server", Snackbar.LENGTH_LONG).show()
            }
            setLoading(false, binding.btnSubmitPelayanan)
        }
    }

    private fun submitVaksinasi() {
        val tanggal = binding.etTanggalVaksinasi.text.toString().trim()
        val kecamatan = binding.etKecamatanVaksinasi.text.toString().trim()
        val desa = binding.etDesaVaksinasi.text.toString().trim()
        val jenisVaksin = binding.etJenisVaksin.text.toString().trim()
        val spesies = binding.etSpesiesVaksinasi.text.toString().trim()
        val jmlEkor = binding.etJmlEkor.text.toString().trim().toIntOrNull() ?: 0

        val missing = mutableListOf<String>()
        if (tanggal.isEmpty()) missing.add("Tanggal")
        if (kecamatan.isEmpty()) missing.add("Kecamatan")
        if (desa.isEmpty()) missing.add("Desa")
        if (jenisVaksin.isEmpty()) missing.add("Jenis Vaksin")
        if (spesies.isEmpty()) missing.add("Spesies")
        if (jmlEkor == 0) missing.add("Jumlah Ekor")

        if (missing.isNotEmpty()) {
            Snackbar.make(binding.root, "Isi: ${missing.joinToString()}", Snackbar.LENGTH_LONG).show()
            return
        }

        setLoading(true, binding.btnSubmitVaksinasi)
        lifecycleScope.launch {
            try {
                val request = SubmitVaksinasiRequest(
                    tanggal = tanggal,
                    kecamatan = kecamatan,
                    desa = desa,
                    jenisVaksin = jenisVaksin,
                    spesies = spesies,
                    jmlEkor = jmlEkor
                )
                val response = RetrofitClient.instance.submitVaksinasi(request)
                if (response.success) {
                    Snackbar.make(binding.root, response.message ?: "Berhasil!", Snackbar.LENGTH_LONG).show()
                    clearVaksinasiForm()
                } else {
                    Snackbar.make(binding.root, response.message ?: "Gagal", Snackbar.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                Snackbar.make(binding.root, "Gagal terhubung ke server", Snackbar.LENGTH_LONG).show()
            }
            setLoading(false, binding.btnSubmitVaksinasi)
        }
    }

    private fun submitKegiatan() {
        val tanggal = binding.etTanggalKegiatan.text.toString().trim()
        val jenisKegiatan = binding.etJenisKegiatan.text.toString().trim()
        val petugas = binding.etPetugas.text.toString().trim()
        val keterangan = binding.etKeterangan.text.toString().trim()

        val missing = mutableListOf<String>()
        if (tanggal.isEmpty()) missing.add("Tanggal")
        if (jenisKegiatan.isEmpty()) missing.add("Jenis Kegiatan")
        if (petugas.isEmpty()) missing.add("Petugas")
        if (keterangan.isEmpty()) missing.add("Keterangan")

        if (missing.isNotEmpty()) {
            Snackbar.make(binding.root, "Isi: ${missing.joinToString()}", Snackbar.LENGTH_LONG).show()
            return
        }

        setLoading(true, binding.btnSubmitKegiatan)
        lifecycleScope.launch {
            try {
                val request = SubmitKegiatanRequest(
                    tanggal = tanggal,
                    jenisKegiatan = jenisKegiatan,
                    petugas = petugas,
                    keterangan = keterangan
                )
                val response = RetrofitClient.instance.submitKegiatan(request)
                if (response.success) {
                    Snackbar.make(binding.root, response.message ?: "Berhasil!", Snackbar.LENGTH_LONG).show()
                    clearKegiatanForm()
                } else {
                    Snackbar.make(binding.root, response.message ?: "Gagal", Snackbar.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                Snackbar.make(binding.root, "Gagal terhubung ke server", Snackbar.LENGTH_LONG).show()
            }
            setLoading(false, binding.btnSubmitKegiatan)
        }
    }

    private fun setLoading(loading: Boolean, button: com.google.android.material.button.MaterialButton) {
        button.isEnabled = !loading
        button.text = if (loading) "Mengirim…" else getString(R.string.btn_submit)
    }

    private fun clearPelayananForm() {
        binding.etDesaPelayanan.text?.clear()
        binding.etPemilik.text?.clear()
        binding.etKelamin.text?.clear()
        binding.etUmur.text?.clear()
        binding.etDiagnosis.text?.clear()
        binding.etGejala.text?.clear()
        binding.etObat.text?.clear()
        binding.etJmlSakit.text?.clear()
        binding.etJmlPopulasi.text?.clear()
    }

    private fun clearVaksinasiForm() {
        binding.etDesaVaksinasi.text?.clear()
        binding.etJenisVaksin.text?.clear()
        binding.etJmlEkor.text?.clear()
    }

    private fun clearKegiatanForm() {
        binding.etJenisKegiatan.text?.clear()
        binding.etPetugas.text?.clear()
        binding.etKeterangan.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
