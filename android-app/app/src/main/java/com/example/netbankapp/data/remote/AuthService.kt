package com.example.netbankapp.data.remote

import com.example.netbankapp.data.model.LoginRequest
import com.example.netbankapp.data.model.LoginResponse
import com.example.netbankapp.data.model.RegisterRequest
import com.example.netbankapp.data.model.RegisterResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthService(private val client: HttpClient) {
    suspend fun login(request: LoginRequest): LoginResponse {
        return client.post(HttpRoutes.LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequest): RegisterResponse {
        return client.post(HttpRoutes.REGISTER) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}