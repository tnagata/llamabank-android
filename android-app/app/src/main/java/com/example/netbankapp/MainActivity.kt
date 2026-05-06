package com.example.netbankapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.netbankapp.data.local.AuthPreferences
import com.example.netbankapp.data.remote.AuthService
import com.example.netbankapp.data.remote.NetworkModule
import com.example.netbankapp.ui.BalanceScreen
import com.example.netbankapp.ui.HomePage
import com.example.netbankapp.ui.LoginScreen
import com.example.netbankapp.ui.theme.NetBankAppTheme
import com.example.netbankapp.ui.viewmodel.RegisterViewModel
import com.example.netbankapp.ui.RegisterScreen
import com.example.netbankapp.data.repository.AuthRepository
import com.example.netbankapp.ui.ProfileScreen
import com.example.netbankapp.data.repository.UserRepository
import com.example.netbankapp.ui.HistoryScreen

import com.example.netbankapp.ui.TransferScreen
import com.example.netbankapp.ui.UploadScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authService = NetworkModule.authService
        val authPreferences = AuthPreferences(applicationContext)

        val viewModelFactory = ViewModelFactory(authService)

        setContent {
            NetBankAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomePage(navController = navController)
                        }
                        composable("login") {
                            LoginScreen(
                                authService = authService,
                                authPreferences = authPreferences,
                                onLoginSuccess = {
                                    navController.navigate("balance") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                navController = navController,
                                authRepository = AuthRepository(authService),
                                authPreferences = authPreferences
                            )
                        }
                        composable("balance") {
                            BalanceScreen(
                                accountService = NetworkModule.accountService,
                                authPreferences = authPreferences,
                                navController = navController
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                navController = navController,
                                userRepository = UserRepository(NetworkModule.userService),
                                accountService = NetworkModule.accountService,
                                authPreferences = authPreferences
                            )
                        }
                        composable("history") {
                            HistoryScreen(
                                accountService = NetworkModule.accountService,
                                authPreferences = authPreferences,
                                navController = navController
                            )
                        }
                        composable("transfer") {
                            TransferScreen(
                                navController = navController,
                                accountService = NetworkModule.accountService,
                                authPreferences = authPreferences
                            )
                        }
                        composable("upload") {
                            UploadScreen(
                                navController = navController,
                                accountService = NetworkModule.accountService,
                                authPreferences = authPreferences
                            )
                        }
                    }
                }
            }
        }
    }
}

class ViewModelFactory(private val authService: AuthService) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(authService) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}