package com.example.netbankapp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.* 
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.model.LoginRequest
import com.example.netbankapp.data.remote.AuthService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authService: AuthService,
    authPreferences: AuthPreferences,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "ログイン", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("ユーザー名") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("パスワード") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    try {
                        val response = authService.login(LoginRequest(username, password))
                        authPreferences.saveToken(response.token)
                        authPreferences.saveUserId(response.id)
                        authPreferences.saveUsername(response.username)
                        authPreferences.saveAccountNumber(response.account_number)
                        authPreferences.saveName(response.name)
                        Toast.makeText(context, "ログインしました", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    } catch (e: Exception) {
                        val errorMessage = "ログインに失敗しました: ${e.localizedMessage ?: e.message ?: "不明なエラー"}"
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                        android.util.Log.e("LoginScreen", "Login failed", e)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ログイン")
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onNavigateToRegister) {
            Text("口座開設はこちら")
        }
    }
}