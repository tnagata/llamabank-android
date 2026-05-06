use axum::{extract::{Path, State}, Json};
use crate::models::Transaction;
use crate::AppState;
use crate::error::AppError;
use crate::middleware::auth::AuthUser;

pub async fn get_history(
    Path(account_number): Path<String>,
    State(app_state): State<AppState>,
    AuthUser(_user): AuthUser, // Authenticated but no ownership check
) -> Result<Json<Vec<Transaction>>, AppError> {

    let transactions = sqlx::query_as::<_, Transaction>(
        "SELECT id, from_account, to_account, amount, memo, created_at FROM transactions WHERE from_account = $1 OR to_account = $2 ORDER BY created_at DESC"
    )
    .bind(&account_number)
    .bind(&account_number)
    .fetch_all(&*app_state.db_pool).await?;

    Ok(Json(transactions))
}
