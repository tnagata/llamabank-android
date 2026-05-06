use axum::{
    extract::{Path, State},
    Json,
};
use crate::models::Account;
use crate::AppState;
use crate::middleware::auth::AuthUser;
use crate::error::AppError;

pub async fn get_balance(
    State(state): State<AppState>,
    AuthUser(_user): AuthUser, // Ensure authenticated, but don't check ownership to match Go
    Path(account_number): Path<String>
) -> Result<Json<Account>, AppError> {
    
    let account = sqlx::query_as::<_, Account>("SELECT id, account_number, balance FROM accounts WHERE account_number = $1")
        .bind(account_number)
        .fetch_optional(&*state.db_pool).await?;

    match account {
        Some(acc) => Ok(Json(acc)),
        None => Err(AppError::InternalServerError("Failed to retrieve balance".to_string())), // Go returns 500 on error (implied "failed to get account") or empty? Go logs error and returns 500.
    }
}