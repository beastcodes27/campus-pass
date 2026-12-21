package com.example.campuspass.data

import com.example.campuspass.data.local.SessionStore
import com.example.campuspass.data.remote.AuthApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

enum class Role {
    Student, Organiser;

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

class AuthRepository(
    private val api: AuthApi,
    private val sessionStore: SessionStore,
) {
    suspend fun login(email: String, password: String): LoginResult = try {
        val response = api.login(email, password)
        val role = Role.fromApi(response.role)
        if (role == null || response.token.isBlank()) {
            LoginResult.ServerError
        } else {
            sessionStore.save(response.token, role)
            LoginResult.Success(role)
        }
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

    suspend fun logout() = sessionStore.clear()
}
