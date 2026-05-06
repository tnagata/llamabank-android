package com.example.netbankapp.data.repository

import com.example.netbankapp.data.remote.AuthService
import com.example.netbankapp.data.model.RegisterRequest
import com.example.netbankapp.data.model.RegisterResponse
import retrofit2.Response

class AuthRepository(private val authService: AuthService) {

    suspend fun register(username: String, password: String, name: String, accountNumber: String, amount: Double): RegisterResponse {
        val request = RegisterRequest(username, password, name, accountNumber, amount)
        return authService.register(request)
    }
}
