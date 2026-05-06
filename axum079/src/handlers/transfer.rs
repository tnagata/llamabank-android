use axum::{extract::State, Json};
use sqlx::Row;
use crate::models::TransferRequest;
use tracing::info;
use crate::AppState;
use crate::middleware::auth::AuthUser;
use crate::error::AppError;

pub async fn transfer(
    State(app_state): State<AppState>,
    AuthUser(_user): AuthUser, // Authenticated but no ownership check to match Go
    Json(transfer_request): Json<TransferRequest>,
) -> Result<Json<serde_json::Value>, AppError> {
    
    let mut tx = app_state.db_pool.begin().await?;
    info!("Received transfer request: {:?}", transfer_request);

    // Get sender's account
    let from_account_row = sqlx::query("SELECT id, balance FROM accounts WHERE account_number = $1")
        .bind(&transfer_request.from_account)
        .fetch_optional(&mut *tx).await?;

    let (from_account_id, from_balance): (i64, f64) = match from_account_row {
        Some(row) => (row.get("id"), row.get("balance")),
        None => {
            info!("Sender account not found: {}", transfer_request.from_account);
            return Err(AppError::BadRequest("Sender account not found".to_string())); // Go returns 500 usually but here we can be slightly better or match Go's "failed to process" which is generic. I'll stick to a readable error.
        }
    };

    // Check if sender has sufficient funds
    if from_balance < transfer_request.amount {
        info!("Insufficient funds for transfer. Sender balance: {}, Amount: {}", from_balance, transfer_request.amount);
        return Err(AppError::BadRequest("Insufficient funds".to_string())); // Go returns generic 500 if Transfer fails with error "insufficient funds"
    }

    // Get receiver's account
    let to_account_row = sqlx::query("SELECT id, balance FROM accounts WHERE account_number = $1")
        .bind(&transfer_request.to_account)
        .fetch_optional(&mut *tx).await?;

    let (to_account_id, to_balance): (i64, f64) = match to_account_row {
        Some(row) => (row.get("id"), row.get("balance")),
        None => {
            info!("Receiver account not found: {}", transfer_request.to_account);
            return Err(AppError::BadRequest("Receiver account not found".to_string()));
        }
    };

    // Update sender's balance
    sqlx::query("UPDATE accounts SET balance = $1 WHERE id = $2")
        .bind(from_balance - transfer_request.amount)
        .bind(from_account_id)
        .execute(&mut *tx).await?;

    // Update receiver's balance
    sqlx::query("UPDATE accounts SET balance = $1 WHERE id = $2")
        .bind(to_balance + transfer_request.amount)
        .bind(to_account_id)
        .execute(&mut *tx).await?;

    // Record transaction
    sqlx::query(
        "INSERT INTO transactions (from_account, to_account, amount, memo, created_at) VALUES ($1, $2, $3, $4, CURRENT_TIMESTAMP)"
    )
    .bind(&transfer_request.from_account)
    .bind(&transfer_request.to_account)
    .bind(transfer_request.amount)
    .bind(&transfer_request.memo)
    .execute(&mut *tx).await?;

    tx.commit().await?;

    Ok(Json(serde_json::json!({"message": "Transfer successful"})))
}
