package com.example.campuspass.data.remote

import com.example.campuspass.data.local.SessionStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds "Authorization: Bearer <token>" when logged in. If the server rejects that token
 * with 401, the session is cleared; the nav host watches the session and opens Login.
 *
 * runBlocking is fine here: OkHttp calls interceptors on its own background threads,
 * and DataStore serves reads from memory after the first one.
 */
class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { sessionStore.session.first()?.token }
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            runBlocking { sessionStore.clearIfToken(token) }
        }
        return response
    }
}
