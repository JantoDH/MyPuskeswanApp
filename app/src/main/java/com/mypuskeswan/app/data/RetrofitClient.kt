package com.mypuskeswan.app.data

import android.content.Context
import okhttp3.*
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import kotlinx.serialization.json.Json
import com.jakewharton.retrofit.retrofit2.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType

/**
 * Retrofit client dengan session cookie persistence.
 * Cookie disimpan ke SharedPreferences agar session tetap aktif
 * walaupun app ditutup dan dibuka kembali.
 */
object RetrofitClient {

    // Ganti URL ini sesuai server. Untuk production pakai HTTPS domain.
    // Production:  https://overview.mypuskeswansrl.web.id/
    // Development:  http://43.157.243.94:5000/
    private const val BASE_URL = "https://overview.mypuskeswansrl.web.id/"

    private lateinit var cookieJar: SimpleCookieJar

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    fun init(context: Context) {
        cookieJar = SimpleCookieJar(context)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(logging)
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }

    fun getCookieJar(): SimpleCookieJar = cookieJar

    /**
     * Simple CookieJar yang persist ke SharedPreferences.
     * Menyimpan cookie session Flask.
     */
    class SimpleCookieJar(context: Context) : CookieJar {
        private val prefs = context.getSharedPreferences("cookie_store", Context.MODE_PRIVATE)
        private val cookies: MutableList<Cookie> = mutableListOf()

        init {
            // Load saved cookies on init
            loadFromPrefs()
        }

        @Synchronized
        override fun saveFromResponse(url: HttpUrl, newCookies: List<Cookie>) {
            // Remove old cookies with same name+domain, add new
            for (cookie in newCookies) {
                cookies.removeAll { it.name == cookie.name && it.domain == cookie.domain }
                cookies.add(cookie)
            }
            saveToPrefs()
        }

        @Synchronized
        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val now = System.currentTimeMillis()
            return cookies.filter { it.expiresAt > now }
        }

        @Synchronized
        fun clear() {
            cookies.clear()
            prefs.edit().clear().apply()
        }

        private fun saveToPrefs() {
            val sb = StringBuilder()
            for (cookie in cookies) {
                sb.append(cookie.name).append("=")
                sb.append(cookie.value).append("; ")
                sb.append("domain=").append(cookie.domain).append("; ")
                sb.append("path=").append(cookie.path).append("; ")
                sb.append("expires=").append(cookie.expiresAt)
                sb.append("\n")
            }
            prefs.edit().putString("cookies", sb.toString()).apply()
        }

        private fun loadFromPrefs() {
            val data = prefs.getString("cookies", "") ?: return
            if (data.isBlank()) return
            for (line in data.split("\n")) {
                if (line.isBlank()) continue
                try {
                    val parts = line.split("; ").associate {
                        val idx = it.indexOf("=")
                        if (idx > 0) it.substring(0, idx) to it.substring(idx + 1)
                        else it to ""
                    }
                    val nameValue = parts.entries.firstOrNull() ?: continue
                    val cookie = Cookie.Builder()
                        .name(nameValue.key)
                        .value(nameValue.value)
                        .domain(parts["domain"] ?: "")
                        .path(parts["path"] ?: "/")
                        .expiresAt(parts["expires"]?.toLongOrNull() ?: Long.MAX_VALUE)
                        .build()
                    cookies.add(cookie)
                } catch (_: Exception) { }
            }
        }
    }
}
