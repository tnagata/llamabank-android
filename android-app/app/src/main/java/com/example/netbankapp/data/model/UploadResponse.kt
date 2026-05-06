package com.example.netbankapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UploadResponse(
    val message: String,
    @SerialName("filePath")
    val file_path: String? = null
)