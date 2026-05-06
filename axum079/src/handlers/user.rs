use axum::{
    extract::{Path, State},
    Json,
};
use crate::models::User;
use crate::AppState;
use crate::middleware::auth::AuthUser;
use crate::error::AppError;

pub async fn get_user_profile(
    Path(username): Path<String>,
    State(app_state): State<AppState>,
    AuthUser(_user): AuthUser, // Middleware ensures user is logged in
) -> Result<Json<User>, AppError> {
    
    let user_profile = sqlx::query_as::<_, User>(
        "SELECT * FROM users WHERE username = $1"
    )
    .bind(username)
    .fetch_optional(&*app_state.db_pool).await?;

    match user_profile {
        Some(u) => Ok(Json(u)),
        None => Err(AppError::NotFound("User not found".to_string())),
    }
}