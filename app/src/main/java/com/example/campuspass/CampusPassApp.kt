package com.example.campuspass

import android.app.Application
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.events.EventsRepository
import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.data.remote.ApiClient

/** Simple manual dependency container; swap for Hilt later if the app grows. */
class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    private val apiClient = ApiClient(sessionStore)
    val authRepository = AuthRepository(apiClient.authApi, sessionStore)
    val eventsRepository = EventsRepository(apiClient.eventsApi)
}

class CampusPassApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
