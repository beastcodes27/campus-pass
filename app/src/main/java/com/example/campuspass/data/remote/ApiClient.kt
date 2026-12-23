package com.example.campuspass.data.remote

import com.example.campuspass.data.local.SessionStore
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(sessionStore: SessionStore) {

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(sessionStore))
        .addInterceptor(
            // BASIC logs method, URL and status only, never the password or the token.
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        )
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val eventsApi: EventsApi = retrofit.create(EventsApi::class.java)
    val ticketsApi: TicketsApi = retrofit.create(TicketsApi::class.java)
    val organiserApi: OrganiserApi = retrofit.create(OrganiserApi::class.java)

    companion object {
        /**
         * Folder that holds the PHP files. 10.0.2.2 is the host machine as seen from the
         * Android emulator (e.g. XAMPP's htdocs/campuspass). On a real phone use your PC's
         * LAN IP, and switch to https:// before release.
         */
        const val BASE_URL = "http://10.0.2.2/campuspass/"

        private val json = Json { ignoreUnknownKeys = true }
    }
}
