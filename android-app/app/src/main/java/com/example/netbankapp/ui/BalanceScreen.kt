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
import com.example.netbankapp.data.remote.AccountService
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BalanceScreen(
    accountService: AccountService,
    authPreferences: AuthPreferences,
    navController: NavController
) {
    val name = authPreferences.getName() ?: "N/A"
    val accountNumber = authPreferences.getAccountNumber() ?: "N/A"
    val token = authPreferences.getToken()

    var balance by remember { mutableStateOf<Double?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(key1 = Unit) {
        if (token != null && accountNumber != "N/A") {
            isLoading = true
            try {
                val response = accountService.getBalance(accountNumber, token)
                balance = response.balance
            } catch (e: Exception) {
                Toast.makeText(context, "残高の読み込みに失敗しました: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        } else {
            Toast.makeText(context, "認証トークンまたは口座番号が見つかりません。", Toast.LENGTH_LONG).show()
        }
    }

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
            Text(text = "ようこそ、${name}さん", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                balance?.let {
                    val formattedBalance = NumberFormat.getCurrencyInstance(Locale.JAPAN).format(it)
                    Text(text = "口座番号: $accountNumber", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "現在の残高: $formattedBalance", style = MaterialTheme.typography.headlineLarge)
                } ?: run {
                    Text(text = "残高を取得できませんでした。", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}