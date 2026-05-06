package com.example.netbankapp.data.remote

import com.example.netbankapp.data.remote.model.ChangePasswordRequest
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*

class UserService(private val client: HttpClient) {
    suspend fun changePassword(request: ChangePasswordRequest) {
        client.post(HttpRoutes.CHANGE_PASSWORD) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }
}
