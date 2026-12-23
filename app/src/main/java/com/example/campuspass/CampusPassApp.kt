package com.example.campuspass

import android.app.Application
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.events.EventsRepository
import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.data.organiser.OrganiserRepository
import com.example.campuspass.data.remote.ApiClient
import com.example.campuspass.data.tickets.AppDatabase
import com.example.campuspass.data.tickets.TicketsRepository

/** Simple manual dependency container; swap for Hilt later if the app grows. */
class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    private val apiClient = ApiClient(sessionStore)
    private val database = AppDatabase.create(app)
    val authRepository = AuthRepository(apiClient.authApi, sessionStore, database.ticketDao())
    val eventsRepository = EventsRepository(apiClient.eventsApi)
    val ticketsRepository = TicketsRepository(apiClient.ticketsApi, database.ticketDao())
    val organiserRepository = OrganiserRepository(apiClient.organiserApi)
}

class CampusPassApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
