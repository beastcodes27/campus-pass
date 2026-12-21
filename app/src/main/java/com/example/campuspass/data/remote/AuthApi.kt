package com.example.campuspass.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

@Serializable
data class LoginResponse(
    val token: String,
    val role: String,
)

interface AuthApi {
    /** 200 → [LoginResponse]; 401 → wrong email or password. */
    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String,
    ): LoginResponse
}
