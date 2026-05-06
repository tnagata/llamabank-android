package com.example.netbankapp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.model.TransferRequest
import com.example.netbankapp.data.remote.AccountService
import kotlinx.coroutines.launch

import androidx.compose.material3.Scaffold

@Composable
fun TransferScreen(
    navController: NavController,
    accountService: AccountService,
    authPreferences: AuthPreferences
) {
    var toAccount by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val fromAccount = authPreferences.getAccountNumber() ?: ""
    val token = authPreferences.getToken() ?: ""

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController, onLogoutClick = {
            authPreferences.clear()
            navController.navigate("home") {
                popUpTo("home") { inclusive = true }
            }
        }) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "送金", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            if (error != null) {
                Text(text = error!!, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (success) {
                Text(text = "送金が完了しました", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = toAccount,
                onValueChange = { toAccount = it },
                label = { Text("送金先口座番号") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("金額") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                label = { Text("メモ") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        error = null
                        success = false
                        try {
                            val amountDouble = amount.toDoubleOrNull()
                            if (amountDouble == null || amountDouble <= 0) {
                                throw Exception("送金額は1円以上の整数を入力してください")
                            }
                            val request = TransferRequest(
                                from_account = fromAccount,
                                to_account = toAccount,
                                amount = amountDouble,
                                memo = memo
                            )
                            accountService.transfer(request, token)
                            success = true
                            Toast.makeText(context, "送金が完了しました", Toast.LENGTH_SHORT).show()
                            navController.navigate("balance")
                        } catch (e: Exception) {
                            error = e.message ?: "送金に失敗しました"
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("送金する")
                }
            }
        }
    }
}