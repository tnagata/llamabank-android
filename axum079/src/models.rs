#![allow(non_snake_case)]
use serde::{Deserialize, Serialize};

#[derive(Serialize, Deserialize, sqlx::FromRow, Debug)]
pub struct User {
    pub id: i64,
    pub username: String,
    pub name: String,
    pub account_number: String,
    #[serde(skip_serializing)]
    pub password_hash: String,
    pub profile_image_path: Option<String>,
}

#[derive(Serialize, Deserialize, sqlx::FromRow, Debug)]
pub struct Account {
    pub id: i64,
    pub account_number: String,
    pub balance: f64,
}

#[derive(Debug, Clone, Serialize, Deserialize, sqlx::FromRow)]
pub struct Transaction {
    pub id: i64,
    pub from_account: String,
    pub to_account: String,
    pub amount: f64,
    pub created_at: chrono::DateTime<chrono::Utc>,
    pub memo: Option<String>, // Go calls it Memo string, but database can be null? Go struct says string. Text can be null.
}

#[derive(Debug, Deserialize)]
pub struct TransferRequest {
    pub from_account: String,
    pub to_account: String,
    pub amount: f64,
    pub memo: String,
}

#[derive(Debug, Deserialize)]
pub struct RegisterRequest {
    pub username: String,
    pub password: String,
    pub account_number: String,
    pub name: String,
    pub amount: f64,
}

#[derive(Debug, Serialize)]
pub struct RegisterResponse {
    pub id: i64,
    pub username: String,
    pub name: String,
    pub account_number: String,
    pub token: String,
}

#[derive(Deserialize)]
pub struct LoginRequest {
    pub username: String,
    pub password: String,
}

// Go ChangePassword Request
#[derive(Deserialize)]
pub struct ChangePasswordRequest {
    pub userID: u64, // Matches Go JSON field "userID"
    pub currentPassword: String, // Matches Go JSON "currentPassword"
    pub newPassword: String, // Matches Go JSON "newPassword"
}

// Upload Response to match generic success or file path
#[derive(Serialize)]
pub struct UploadResponse {
    pub message: String,
    pub file_path: String,
}