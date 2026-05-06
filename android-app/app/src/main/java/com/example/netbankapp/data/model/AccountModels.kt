package com.example.netbankapp.data.model

import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDateTime

@Serializable
data class BalanceResponse(
    val balance: Double
)

@Serializable
data class Transaction(
    val id: Long,
    val from_account: String,
    val to_account: String,
    val amount: Double,
    @Serializable(with = LocalDateTimeSerializer::class)
    val created_at: LocalDateTime,
    val memo: String?
)