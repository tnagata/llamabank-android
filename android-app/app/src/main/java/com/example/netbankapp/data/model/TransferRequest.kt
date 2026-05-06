package com.example.netbankapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TransferRequest(
    val from_account: String,
    val to_account: String,
    val amount: Double,
    val memo: String
)