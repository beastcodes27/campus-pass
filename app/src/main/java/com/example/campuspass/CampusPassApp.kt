package com.example.campuspass

import android.app.Application
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.data.remote.ApiClient

/** Simple manual dependency container; swap for Hilt later if the app grows. */
class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    val authRepository = AuthRepository(ApiClient.authApi, sessionStore)
}

class CampusPassApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
