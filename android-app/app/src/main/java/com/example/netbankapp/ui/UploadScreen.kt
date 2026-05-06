package com.example.netbankapp.ui

import android.net.Uri
import android.provider.OpenableColumns // ファイル名取得のために追加
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.remote.AccountService
import com.example.netbankapp.data.remote.HttpRoutes
import kotlinx.coroutines.launch
import java.io.InputStream
import android.util.Log
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UploadScreen(
    navController: NavController,
    accountService: AccountService,
    authPreferences: AuthPreferences
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var originalFileName by remember { mutableStateOf<String?>(null) } // 選択された元のファイル名を保持
    var profileImageKey by remember { mutableStateOf(System.currentTimeMillis().toString()) }
    var profileImagePath by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val token = authPreferences.getToken() ?: ""
    val username = authPreferences.getUsername() ?: ""

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                if (username.isNotEmpty()) {
                    val response = accountService.getProfile(username, token)
                    profileImagePath = response.profile_image_path
                    profileImageKey = System.currentTimeMillis().toString()
                } else {
                    Toast.makeText(context, "Username not found", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("UploadScreen", "Failed to get profile", e)
                Toast.makeText(context, "Failed to get profile: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            imageUri = uri
            // 選択されたファイルの元の名前を取得
            uri?.let {
                context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    cursor.moveToFirst()
                    originalFileName = cursor.getString(nameIndex)
                }
            }
        }
    )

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
            Text(text = "本人確認写真のアップロード", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            if (message != null) {
                Text(text = message!!, color = if (message!!.contains("失敗")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
            }

            val imageModifier = Modifier
                .size(200.dp)
                .padding(8.dp)

            Box(
                modifier = imageModifier,
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (profileImagePath != null) {
                    val imageUrl = "${HttpRoutes.BASE_URL}/uploads/$profileImagePath?cache_bust=$profileImageKey"
                    Image(
                        painter = rememberAsyncImagePainter(model = imageUrl),
                        contentDescription = "Profile Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("画像が選択されていません")
                }
            }

            Button(onClick = { launcher.launch("image/*") }) {
                Text("画像を選択")
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        message = null
                        Log.d("UploadScreen", "Upload button clicked. imageUri: $imageUri")
                        try {
                            val currentImageUri = imageUri // Nullチェックのためローカル変数にコピー
                            val currentOriginalFileName = originalFileName // 同上

                            if (currentImageUri != null && currentOriginalFileName != null) {
                                val inputStream: InputStream? = context.contentResolver.openInputStream(currentImageUri)
                                val imageBytes = inputStream?.readBytes()
                                inputStream?.close() // InputStreamを閉じる

                                if (imageBytes != null) { // currentOriginalFileNameもチェック対象に
                                    val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
                                    val fileExtension = currentOriginalFileName.substringAfterLast('.', "")
                                    val uniqueFileName = "${username}_photo_${timestamp}${if (fileExtension.isNotEmpty()) ".$fileExtension" else ".jpg"}" // 拡張子がない場合のデフォルトを.jpgなどにすることも検討
                                    Log.d("UploadScreen", "Generated unique file name: $uniqueFileName")

                                    // ★★★ 変更点: 修正された AccountService のメソッドを呼び出す ★★★
                                    val response = accountService.uploadProfileImage(
                                        image = imageBytes,
                                        fileName = uniqueFileName, // 生成したユニークなファイル名を渡す
                                        token = token
                                    )

                                    message = response.message
                                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                                    Log.d("UploadScreen", "Upload successful: ${response.message}")

                                    // Refresh profile image
                                    val profileResponse = accountService.getProfile(username, token)
                                    profileImagePath = profileResponse.profile_image_path
                                    profileImageKey = System.currentTimeMillis().toString()
                                    imageUri = null
                                    originalFileName = null
                                } else {
                                    throw Exception("画像または元のファイル名が取得できませんでした")
                                }
                            } else {
                                throw Exception("画像またはファイル名が選択されていません")
                            }
                        } catch (e: Exception) {
                            message = e.message ?: "アップロードに失敗しました"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            Log.e("UploadScreen", "Upload failed: ${e.message}", e)
                        } finally {
                            isLoading = false
                            Log.d("UploadScreen", "Upload process finished. isLoading: $isLoading")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = imageUri != null && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("アップロード")
                }
            }
        }
    }
}
