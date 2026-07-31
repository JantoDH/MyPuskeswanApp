package com.mypuskeswan.app.data

import com.mypuskeswan.app.data.dto.*
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────
    @POST("api/auth/login")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/auth/me")
    suspend fun getMe(): MeResponse

    @POST("api/auth/logout")
    suspend fun logout(): SimpleResponse

    // ── Overview ──────────────────────────────────────
    @GET("api/overview")
    suspend fun getOverview(
        @Query("year") year: String? = null,
        @Query("month") month: String? = null
    ): OverviewResponse

    // ── Data Table ────────────────────────────────────
    @GET("api/data/table")
    suspend fun getDataTable(
        @Query("page") page: Int = 1,
        @Query("year") year: String? = null,
        @Query("kecamatan") kecamatan: String? = null,
        @Query("spesies") spesies: String? = null,
        @Query("diagnosis") diagnosis: String? = null
    ): DataTableResponse

    @GET("api/diagnosis-list")
    suspend fun getDiagnosisList(): MasterDataResponse

    // ── Vaksinasi ─────────────────────────────────────
    @GET("api/vaksinasi/overview")
    suspend fun getVaksinasiOverview(
        @Query("year") year: String? = null
    ): VaksinasiOverviewResponse

    @GET("api/vaksinasi/table")
    suspend fun getVaksinasiTable(
        @Query("page") page: Int = 1,
        @Query("year") year: String? = null
    ): VaksinasiTableResponse

    // ── Submit ────────────────────────────────────────
    @POST("api/submit/pelayanan")
    @Headers("Content-Type: application/json")
    suspend fun submitPelayanan(@Body body: SubmitPelayananRequest): SubmitResponse

    @POST("api/submit/vaksinasi")
    @Headers("Content-Type: application/json")
    suspend fun submitVaksinasi(@Body body: SubmitVaksinasiRequest): SubmitResponse

    @POST("api/submit/kegiatan")
    @Headers("Content-Type: application/json")
    suspend fun submitKegiatan(@Body body: SubmitKegiatanRequest): SubmitResponse

    // ── Master Data ───────────────────────────────────
    @GET("api/master/kecamatan")
    suspend fun getKecamatanList(): MasterDataResponse

    @GET("api/master/spesies")
    suspend fun getSpesiesList(): MasterDataResponse
}
