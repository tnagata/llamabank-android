use axum::{
    extract::State,
    Json,
};
use bcrypt::{verify, DEFAULT_COST};
use jsonwebtoken::{encode, EncodingKey, Header};
use serde::{Deserialize, Serialize};

use crate::models::{User, RegisterRequest, RegisterResponse, LoginRequest, ChangePasswordRequest};
use crate::AppState;
use crate::error::AppError;
use sqlx::Row;

#[derive(Debug, Serialize, Deserialize)]
pub struct Claims {
    pub id: i64, 
    pub exp: usize,
}

pub async fn register(
    State(state): State<AppState>,
    Json(payload): Json<RegisterRequest>,
) -> Result<Json<RegisterResponse>, AppError> {
    // Validate account_number format
    // Format: 1 Uppercase Letter + 4-6 digits
    let valid_account = {
        let mut chars = payload.account_number.chars();
        match chars.next() {
            Some(c) if c.is_ascii_uppercase() => {
                let remaining: String = chars.collect();
                remaining.len() >= 4 && remaining.len() <= 6 && remaining.chars().all(|c| c.is_ascii_digit())
            }
            _ => false,
        }
    };

    if !valid_account {
        return Err(AppError::BadRequest("Invalid account number format. Must be 1 uppercase letter followed by 4-6 digits.".to_string()));
    }

    let hashed_password = bcrypt::hash(&payload.password, DEFAULT_COST)?;

    let mut tx = state.db_pool.begin().await?;

    // Insert user
    // SQLite supports RETURNING in newer versions.
    let user_id: i64 = sqlx::query(
        "INSERT INTO users (username, name, account_number, password_hash) VALUES ($1, $2, $3, $4) RETURNING id"
    )
    .bind(&payload.username)
    .bind(&payload.name)
    .bind(&payload.account_number)
    .bind(hashed_password)
    .fetch_one(&mut *tx)
    .await?
    .get(0);
    
    sqlx::query(
        "INSERT INTO accounts (account_number, balance) VALUES ($1, $2)"
    )
    .bind(&payload.account_number)
    .bind(payload.amount)
    .execute(&mut *tx).await?;

    tx.commit().await?;

    // Generate Token
    let claims = Claims {
        id: user_id,
        exp: (chrono::Utc::now() + chrono::Duration::hours(24)).timestamp() as usize,
    };
    let token = encode(&Header::default(), &claims, &EncodingKey::from_secret("secret".as_ref()))?; // Using hardcoded secret "secret" as in Go example (os.Getenv("JWT_SECRET_KEY") assumed to be setup or default)

    Ok(Json(RegisterResponse {
        id: user_id,
        username: payload.username,
        name: payload.name,
        account_number: payload.account_number,
        token,
    }))
}

pub async fn login(State(state): State<AppState>, Json(payload): Json<LoginRequest>) -> Result<Json<RegisterResponse>, AppError> { // Reusing RegisterResponse as it matches the structure
    tracing::info!("Attempting to log in user: {}", &payload.username);

    let user = sqlx::query_as::<_, User>("SELECT * FROM users WHERE username = $1")
        .bind(&payload.username)
        .fetch_optional(&*state.db_pool).await?;

    let user = match user {
        Some(u) => u,
        None => return Err(AppError::Unauthorized("Invalid credentials".to_string())),
    };

    if !verify(&payload.password, &user.password_hash).unwrap_or(false) {
        return Err(AppError::Unauthorized("Invalid credentials".to_string()));
    }

    let claims = Claims {
        id: user.id,
        exp: (chrono::Utc::now() + chrono::Duration::hours(24)).timestamp() as usize,
    };

    let token = encode(&Header::default(), &claims, &EncodingKey::from_secret("secret".as_ref()))?;

    Ok(Json(RegisterResponse { 
        id: user.id,
        username: user.username,
        name: user.name,
        account_number: user.account_number,
        token,
    }))
}

pub async fn change_password(
    State(state): State<AppState>,
    Json(payload): Json<ChangePasswordRequest>,
) -> Result<Json<serde_json::Value>, AppError> {
    // Go: POST /auth/change-password
    // Body: { userID, currentPassword, newPassword }
    // No auth middleware check in Go for this route.
    
    let user = sqlx::query_as::<_, User>("SELECT * FROM users WHERE id = $1")
        .bind(payload.userID as i64)
        .fetch_optional(&*state.db_pool).await?;

    let user = match user {
        Some(u) => u,
        None => return Err(AppError::NotFound("User not found".to_string())),
    };

    if !verify(&payload.currentPassword, &user.password_hash).unwrap_or(false) {
        return Err(AppError::Unauthorized("Invalid current password".to_string()));
    }

    let new_hash = bcrypt::hash(&payload.newPassword, DEFAULT_COST)?;

    sqlx::query("UPDATE users SET password_hash = $1 WHERE id = $2")
        .bind(new_hash)
        .bind(user.id)
        .execute(&*state.db_pool).await?;

    Ok(Json(serde_json::json!({"message": "Password updated successfully"})))
}

pub async fn logout() -> Json<serde_json::Value> {
    Json(serde_json::json!({"message": "Successfully logged out"}))
}