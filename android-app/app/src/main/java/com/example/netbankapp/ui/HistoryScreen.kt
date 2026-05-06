package com.example.netbankapp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.remote.AccountService
import com.example.netbankapp.data.model.Transaction
import kotlinx.coroutines.launch
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.format

import androidx.compose.material3.Scaffold
import java.time.format.DateTimeFormatter
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

@Composable
fun HistoryScreen(
    accountService: AccountService,
    authPreferences: AuthPreferences,
    navController: NavController
) {
    val accountNumber = authPreferences.getAccountNumber() ?: "N/A"
    val token = authPreferences.getToken()

    var transactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }


    LaunchedEffect(key1 = Unit) {
        if (token != null && accountNumber != "N/A") {
            isLoading = true
            try {
                val response = accountService.getTransactions(accountNumber, token)
                transactions = response // Adjust based on actual API response structure
            } catch (e: Exception) {
                error = "取引履歴の取得に失敗しました: ${e.message}"
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        } else {
            error = "認証トークンまたは口座番号が見つかりません。"
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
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
            verticalArrangement = Arrangement.Top
        ) {
            Text(text = "取引履歴", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else if (error != null) {
                Text(text = error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            } else {
                if (transactions.isEmpty()) {
                    Text(text = "取引履歴はありません。", style = MaterialTheme.typography.bodyLarge)
                } else {
                    Box(modifier = Modifier.weight(1f)) {
                        TransactionList(transactions = transactions, currentUserAccount = accountNumber)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { navController.navigate("balance") }) {
                    Text("残高表示")
                }
                Button(onClick = { navController.navigate("transfer") }) {
                    Text("送金処理")
                }
                Button(onClick = { navController.navigate("upload") }) {
                    Text("アップロード")
                }
            }
        }
    }
}

@Composable
fun TransactionList(transactions: List<Transaction>, currentUserAccount: String) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("日時", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
                Text("内容", modifier = Modifier.weight(3f), fontWeight = FontWeight.Bold)
                Text("金額", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold)
                Text("メモ", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold)
            }
            Divider()
        }
        // Items
        items(transactions) { transaction ->
            TransactionItem(transaction = transaction, currentUserAccount = currentUserAccount)
            Divider()
        }
    }
}

@Composable
fun TransactionItem(transaction: Transaction, currentUserAccount: String) {
    val formatter = remember { DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm") }

    val formattedDateTime = transaction.created_at
        .toInstant(TimeZone.UTC)
        .toLocalDateTime(TimeZone.of("Asia/Tokyo"))
        .toJavaLocalDateTime()
        .format(formatter)


    val isSent = transaction.from_account == currentUserAccount
    val displayMessage = if (isSent) {
        "${transaction.to_account}へ出金"
    } else {
        "${transaction.from_account}から入金"
    }
    val amountColor = if (isSent) Color.Red else Color.Green
    val amountPrefix = if (isSent) "-" else "+"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = formattedDateTime, modifier = Modifier.weight(2f))
        Text(
            text = displayMessage,
            modifier = Modifier.weight(3f)
        )
        Text(
            text = "$amountPrefix${transaction.amount.toLong()}円",
            color = amountColor,
            modifier = Modifier.weight(1.5f)
        )
        Text(text = transaction.memo ?: "", modifier = Modifier.weight(1.5f))
    }
}