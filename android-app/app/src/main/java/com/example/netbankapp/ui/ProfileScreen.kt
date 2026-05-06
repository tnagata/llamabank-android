package com.example.netbankapp.ui

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.netbankapp.data.repository.UserRepository
import kotlinx.coroutines.launch
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.remote.AccountService
import com.example.netbankapp.data.remote.HttpRoutes

import androidx.compose.material3.Scaffold

@Composable
fun ProfileScreen(
    navController: NavController,
    userRepository: UserRepository,
    accountService: AccountService,
    authPreferences: AuthPreferences
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var profileImagePath by remember { mutableStateOf<String?>(null) }
    var profileImageKey by remember { mutableStateOf(System.currentTimeMillis().toString()) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val token = authPreferences.getToken() ?: ""
    val username = authPreferences.getUsername() ?: ""

    LaunchedEffect(Unit) {
        if (username.isNotEmpty() && token.isNotEmpty()) {
            try {
                val response = accountService.getProfile(username, token)
                profileImagePath = response.profile_image_path
            } catch (e: Exception) {
                Log.e("ProfileScreen", "Failed to get profile", e)
            }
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
            verticalArrangement = Arrangement.Top // 一番上に表示するためにTopに変更
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // プロフィール画像の表示
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (profileImagePath != null) {
                    val imageUrl = "${HttpRoutes.BASE_URL}/uploads/$profileImagePath?cache_bust=$profileImageKey"
                    Image(
                        painter = rememberAsyncImagePainter(model = imageUrl),
                        contentDescription = "Profile Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // 画像がない場合のプレースホルダー（マテリアルアイコンなど）
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("No Image", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "パスワード変更", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = oldPassword,
                onValueChange = { oldPassword = it },
                label = { Text("古いパスワード") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("新しいパスワード") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("新しいパスワードの確認") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (newPassword != confirmPassword) {
                        Toast.makeText(context, "新しいパスワードが一致しません", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            val userId = authPreferences.getUserId()
                            if (userId == -1L) {
                                throw Exception("ユーザーIDが見つかりません")
                            }
                            userRepository.changePassword(userId, oldPassword, newPassword)
                            Toast.makeText(context, "パスワードを変更しました", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "パスワードの変更に失敗しました: ${e.message}", Toast.LENGTH_SHORT).show()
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
                    Text("変更する")
                }
            }
        }
    }
}
