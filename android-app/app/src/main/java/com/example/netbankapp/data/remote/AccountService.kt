// app/src/main/java/com/example/netbankapp/data/remote/AccountService.kt
package com.example.netbankapp.data.remote

import com.example.netbankapp.data.model.BalanceResponse
import com.example.netbankapp.data.model.Transaction
import com.example.netbankapp.data.model.TransferRequest
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

import com.example.netbankapp.data.model.ProfileResponse
import com.example.netbankapp.data.model.UploadResponse
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.statement.*

class AccountService(private val client: HttpClient) {
    suspend fun getBalance(accountNumber: String, token: String): BalanceResponse {
        // HttpRoutes を使用するように修正
        return client.get("${HttpRoutes.ACCOUNTS}/$accountNumber") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun getTransactions(accountNumber: String, token: String): List<Transaction> {
        // HttpRoutes を使用するように修正
        return client.get("${HttpRoutes.TRANSACTIONS}/$accountNumber") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }

    suspend fun transfer(request: TransferRequest, token: String) {
        // HttpRoutes を使用するように修正
        client.post(HttpRoutes.TRANSFER) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(request)
        }
    }

    suspend fun uploadProfileImage(
        image: ByteArray,
        fileName: String,
        token: String
    ): UploadResponse {
        // HttpRoutes を使用するように修正
        val response: HttpResponse = client.post(HttpRoutes.UPLOAD) {
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(MultiPartFormDataContent(
                formData {
                    append("image", image, Headers.build {
                        append(HttpHeaders.ContentType, ContentType.Image.JPEG.toString())
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                }
            ))
        }
        return response.body()
    }

    suspend fun getProfile(username: String, token: String): ProfileResponse {
        // HttpRoutes を使用するように修正
        return client.get("${HttpRoutes.USER}/$username") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }
}
