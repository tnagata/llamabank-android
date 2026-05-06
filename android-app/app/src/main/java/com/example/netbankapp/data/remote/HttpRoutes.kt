// app/src/main/java/com/example/netbankapp/data/remote/HttpRoutes.kt
package com.example.netbankapp.data.remote

object HttpRoutes {
    const val BASE_URL = "http://10.0.2.2:3001" // エミュレータ用　http://192.168.1.57:3001 xiaomi用

    // UserServiceで使用
    const val CHANGE_PASSWORD = "$BASE_URL/auth/change-password"

    // AuthServiceで使用
    const val LOGIN = "$BASE_URL/auth/login"
    const val REGISTER = "$BASE_URL/auth/register"

    // AccountServiceで使用するエンドポイントを追加
    const val ACCOUNTS = "$BASE_URL/api/balance"
    const val TRANSACTIONS = "$BASE_URL/api/history"
    const val TRANSFER = "$BASE_URL/api/transactions/transfer"
    const val UPLOAD = "$BASE_URL/api/upload"
    const val USER = "$BASE_URL/api/user"
}
