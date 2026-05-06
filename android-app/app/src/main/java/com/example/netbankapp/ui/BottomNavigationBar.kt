package com.example.netbankapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

sealed class NavigationItem(val route: String, val icon: ImageVector, val title: String) {
    object Balance : NavigationItem("balance", Icons.Filled.AccountBalance, "残高")
    object History : NavigationItem("history", Icons.Filled.History, "履歴")
    object Transfer : NavigationItem("transfer", Icons.AutoMirrored.Filled.Send, "送金")
    object Upload : NavigationItem("upload", Icons.Filled.CloudUpload, "アップロード")
    object Profile : NavigationItem("profile", Icons.Filled.Person, "プロファイル")
}

@Composable
fun BottomNavigationBar(navController: NavController, onLogoutClick: () -> Unit) {
    val items = listOf(
        NavigationItem.Balance,
        NavigationItem.History,
        NavigationItem.Transfer,
        NavigationItem.Upload,
        NavigationItem.Profile
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = navController.currentDestination?.route == item.route,
                onClick = { navController.navigate(item.route) }
            )
        }
        NavigationBarItem(
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "ログアウト") },
            label = { Text("ログアウト") },
            selected = false, // ログアウトは選択状態を持たない
            onClick = onLogoutClick
        )
    }
}