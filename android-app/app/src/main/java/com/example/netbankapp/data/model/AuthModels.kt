package com.example.netbankapp.data.model


import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val id: Long,
    val token: String,
    val username: String,
    val name: String,
    val account_number: String
)

@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val name: String,
    val account_number: String,
    val amount: Double = 0.0 // amount is required in Rust RegisterRequest
)

@Serializable
data class RegisterResponse(
    val id: Long,
    val username: String,
    val name: String,
    val account_number: String,
    val token: String // RegisterResponse in Rust also has token
)

@Serializable
data class UserProfileResponse(
    val id: Long,
    val username: String,
    val name: String,
    val account_number: String,
    val profile_image_path: String?
)

