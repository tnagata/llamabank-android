package com.example.netbankapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val id: Long,
    val username: String,
    val name: String,
    val account_number: String,
    val profile_image_path: String?
)
