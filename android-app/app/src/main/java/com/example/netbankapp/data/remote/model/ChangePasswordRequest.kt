package com.example.netbankapp.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class ChangePasswordRequest(
    val userID: Long,
    val currentPassword: String,
    val newPassword: String
)
