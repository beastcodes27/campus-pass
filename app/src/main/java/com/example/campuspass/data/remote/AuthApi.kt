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

    /** 201 → [LoginResponse] (the new user is logged in); 409 → email already registered. */
    @FormUrlEncoded
    @POST("register.php")
    suspend fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("role") role: String,
    ): LoginResponse
}
