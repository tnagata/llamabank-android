package com.example.netbankapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.netbankapp.data.remote.AuthService
import com.example.netbankapp.data.model.RegisterRequest // 仮のデータクラス
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// 仮のデータクラス（実際のAPI仕様に合わせてください）
data class RegisterRequest(
    val username: String,
    val email: String,
    val passkey: String // APIの仕様に合わせてください
)

data class AuthResponse( // Login と Register で共通のレスポンスかもしれません
    val token: String,
    val userId: String
    // その他必要な情報
)

class RegisterViewModel(private val authService: AuthService) : ViewModel() {

    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Idle)
    val registrationState: StateFlow<RegistrationState> = _registrationState

    fun registerUser(registerRequest: RegisterRequest) {
        viewModelScope.launch {
            _registrationState.value = RegistrationState.Loading
            try {
                // AuthServiceの適切なメソッドを呼び出す
                // 例: val response = authService.register(registerRequest)
                // この部分はAuthServiceの実装に依存します。
                // 以下は仮の呼び出しです。
                // authService.register(username = registerRequest.username, email = registerRequest.email, passkey = registerRequest.passkey)

                // 実際にはAuthServiceのメソッドを呼び出し、その結果を処理します
                // 例:
                // val response: AuthResponse = authService.register(registerRequest)
                // _registrationState.value = RegistrationState.Success(response)

                // 仮の成功処理（実際のAuthServiceのメソッドに置き換えてください）
                _registrationState.value =
                    RegistrationState.Success(AuthResponse("dummy_token", "dummy_user_id"))
                println("Registration attempt for ${registerRequest.username}")


            } catch (e: Exception) {
                _registrationState.value = RegistrationState.Error(e.message ?: "Unknown error")
                println("Registration failed: ${e.message}")
            }
        }
    }
}

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Loading : RegistrationState()
    data class Success(val authResponse: AuthResponse) : RegistrationState() // 成功時のデータ
    data class Error(val message: String) : RegistrationState()
}