package com.example.netbankapp.data.repository

import com.example.netbankapp.data.remote.UserService
import com.example.netbankapp.data.remote.model.ChangePasswordRequest

class UserRepository(private val userService: UserService) {

    suspend fun changePassword(userId: Long, currentPassword: String, newPassword: String) {
        val request = ChangePasswordRequest(userId, currentPassword, newPassword)
        userService.changePassword(request)
    }
}
