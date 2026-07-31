package com.mypuskeswan.app.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ─── Auth ──────────────────────────────────────────────

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String? = null,
    val user: UserInfo? = null
)

@Serializable
data class UserInfo(
    val username: String,
    val name: String,
    val role: String
)

@Serializable
data class MeResponse(
    val username: String,
    val name: String,
    val role: String
)

@Serializable
data class SimpleResponse(
    val success: Boolean,
    val message: String? = null
)

// ─── Overview ──────────────────────────────────────────

@Serializable
data class OverviewResponse(
    @SerialName("total_records") val totalRecords: Int = 0,
    @SerialName("total_sakit") val totalSakit: Int = 0,
    @SerialName("n_spesies") val nSpesies: Int = 0,
    @SerialName("n_diagnosis") val nDiagnosis: Int = 0,
    @SerialName("n_kecamatan") val nKecamatan: Int = 0,
    @SerialName("n_desa") val nDesa: Int = 0,
    @SerialName("year_label") val yearLabel: String = "",
    val years: Map<String, Int> = emptyMap()
)

// ─── Data Table ────────────────────────────────────────

@Serializable
data class DataTableResponse(
    val data: List<PelayananRecord> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 50,
    @SerialName("total_pages") val totalPages: Int = 0
)

@Serializable
data class PelayananRecord(
    val id: Int = 0,
    val tanggal: String = "",
    val kecamatan: String = "",
    val desa: String = "",
    @SerialName("nama_pemilik") val namaPemilik: String = "",
    val spesies: String = "",
    @SerialName("jenis_kelamin") val jenisKelamin: String = "",
    val umur: String = "",
    val diagnosis: String = "",
    @SerialName("gejala_klinis") val gejalaKlinis: String = "",
    @SerialName("obat_dosis") val obatDosis: String = "",
    @SerialName("jml_hewan_sakit") val jmlHewanSakit: Int = 0,
    @SerialName("jml_populasi") val jmlPopulasi: Int = 0
)

// ─── Vaksinasi ─────────────────────────────────────────

@Serializable
data class VaksinasiOverviewResponse(
    @SerialName("total_kegiatan") val totalKegiatan: Int = 0,
    @SerialName("total_ekor") val totalEkor: Int = 0,
    @SerialName("n_jenis_vaksin") val nJenisVaksin: Int = 0,
    @SerialName("n_spesies") val nSpesies: Int = 0,
    @SerialName("n_kecamatan") val nKecamatan: Int = 0,
    @SerialName("n_desa") val nDesa: Int = 0,
    @SerialName("year_label") val yearLabel: String = ""
)

@Serializable
data class VaksinasiTableResponse(
    val data: List<VaksinasiRecord> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 50,
    @SerialName("total_pages") val totalPages: Int = 0
)

@Serializable
data class VaksinasiRecord(
    val id: Int = 0,
    val tanggal: String = "",
    val kecamatan: String = "",
    val desa: String = "",
    @SerialName("jenis_vaksin") val jenisVaksin: String = "",
    val spesies: String = "",
    @SerialName("jml_ekor") val jmlEkor: Int = 0
)

// ─── Submit DTOs ───────────────────────────────────────

@Serializable
data class SubmitPelayananRequest(
    val tanggal: String,
    val kecamatan: String,
    val desa: String,
    @SerialName("nama_pemilik") val namaPemilik: String,
    val spesies: String,
    @SerialName("jenis_kelamin") val jenisKelamin: String,
    val umur: String,
    val diagnosis: String,
    val gejala: String,
    @SerialName("obat_dosis") val obatDosis: String,
    @SerialName("jml_sakit") val jmlSakit: Int,
    @SerialName("jml_populasi") val jmlPopulasi: Int
)

@Serializable
data class SubmitVaksinasiRequest(
    val tanggal: String,
    val kecamatan: String,
    val desa: String,
    @SerialName("jenis_vaksin") val jenisVaksin: String,
    val spesies: String,
    @SerialName("jml_ekor") val jmlEkor: Int
)

@Serializable
data class SubmitKegiatanRequest(
    val tanggal: String,
    @SerialName("jenis_kegiatan") val jenisKegiatan: String,
    val petugas: String,
    val keterangan: String
)

@Serializable
data class SubmitResponse(
    val success: Boolean,
    val id: Int? = null,
    val message: String? = null
)

// ─── Master Data ───────────────────────────────────────

@Serializable
data class MasterDataResponse(
    val data: List<String> = emptyList()
)
