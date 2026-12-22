package com.example.campuspass.data

import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.data.remote.AuthApi
import com.example.campuspass.data.remote.LoginResponse
import com.example.campuspass.data.tickets.TicketDao
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

enum class Role(val apiValue: String) {
    Student("student"), Organiser("organiser");

    companion object {
        fun fromApi(value: String): Role? = when (value.trim().lowercase()) {
            "student" -> Student
            "organiser", "organizer" -> Organiser
            else -> null
        }
    }
}

sealed interface LoginResult {
    data class Success(val role: Role) : LoginResult
    data object WrongCredentials : LoginResult
    data object NoInternet : LoginResult
    data object ServerError : LoginResult
}

sealed interface RegisterResult {
    data class Success(val role: Role) : RegisterResult
    data object EmailTaken : RegisterResult
    data object Invalid : RegisterResult
    data object NoInternet : RegisterResult
    data object ServerError : RegisterResult
}

class AuthRepository(
    private val api: AuthApi,
    private val sessionStore: SessionStore,
    private val ticketDao: TicketDao,
) {
    suspend fun login(email: String, password: String): LoginResult = try {
        val role = saveSession(api.login(email, password))
        if (role == null) LoginResult.ServerError else LoginResult.Success(role)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (e.code() == 401) LoginResult.WrongCredentials else LoginResult.ServerError
    } catch (e: IOException) {
        // No network, DNS failure, server unreachable or timeout.
        LoginResult.NoInternet
    } catch (e: Exception) {
        // Malformed JSON and similar.
        LoginResult.ServerError
    }

    suspend fun register(name: String, email: String, password: String, role: Role): RegisterResult = try {
        val savedRole = saveSession(api.register(name, email, password, role.apiValue))
        if (savedRole == null) RegisterResult.ServerError else RegisterResult.Success(savedRole)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        when (e.code()) {
            409 -> RegisterResult.EmailTaken
            400 -> RegisterResult.Invalid
            else -> RegisterResult.ServerError
        }
    } catch (e: IOException) {
        RegisterResult.NoInternet
    } catch (e: Exception) {
        RegisterResult.ServerError
    }

    /** Clears the token AND the saved tickets, so the next person on this phone sees none. */
    suspend fun logout() {
        ticketDao.deleteAll()
        sessionStore.clear()
    }

    /** Saves token + role; returns null if the server's answer is unusable. */
    private suspend fun saveSession(response: LoginResponse): Role? {
        val role = Role.fromApi(response.role) ?: return null
        if (response.token.isBlank()) return null
        // Tickets left from a previous account (e.g. after a 401) must not show for this one;
        // My tickets fetches the new user's tickets straight away.
        ticketDao.deleteAll()
        sessionStore.save(response.token, role)
        return role
    }
}
