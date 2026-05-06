use axum::{
    Router,
    routing::{get, post},
};
use axum::http::{Method, HeaderValue};
use tower_http::{cors::CorsLayer, trace::TraceLayer, services::ServeDir};
use sqlx::sqlite::{SqlitePool, SqlitePoolOptions};
use std::{sync::Arc, time::Duration};

pub mod handlers;
pub mod error;
pub mod models;
pub mod middleware;

use handlers::auth::{login, register, change_password, logout};
use handlers::accounts::get_balance;
use handlers::transactions::get_history;
use handlers::transfer::transfer;
use handlers::upload::upload_profile_image;
use handlers::user::get_user_profile;

use crate::error::AppError;
use crate::middleware::auth::AuthUser;

#[derive(Clone)]
pub struct AppState {
    pub db_pool: Arc<SqlitePool>,
}

pub async fn create_app(pool: Option<Arc<SqlitePool>>) -> Result<Router, AppError> {
    let db_pool = match pool {
        Some(p) => p,
        None => {
            let db_url = "sqlite:bank.db";
            
            // Ensure the file exists for Sqlite if needed
            let db_url_with_mode = format!("{}?mode=rwc", db_url);

            let pool = SqlitePoolOptions::new()
                .max_connections(5)
                .acquire_timeout(Duration::from_secs(3))
                .connect(&db_url_with_mode)
                .await
                .map_err(|e| {
                    eprintln!("Failed to connect to SQLite database at {}: {}", db_url_with_mode, e);
                    AppError::InternalServerError("Failed to connect to the database.".to_string())
                })?;
            Arc::new(pool)
        }
    };

    // Run database migrations
    sqlx::migrate!("./migrations").run(&*db_pool).await?;

    let app_state = AppState {
        db_pool,
    };

    let app = Router::new()
        .route("/", get(|| async { "Server is running!" }))
        .nest("/auth", auth_routes(app_state.clone()))
        .nest("/api", api_routes(app_state.clone()))
        .layer(TraceLayer::new_for_http())
        .layer(
            CorsLayer::new()
                .allow_origin([
                    "http://127.0.0.1:5173".parse::<HeaderValue>().unwrap(),
                    "http://localhost:5173".parse::<HeaderValue>().unwrap(),
                    "http://localhost:8080".parse::<HeaderValue>().unwrap(),
                ])
                .allow_methods([Method::GET, Method::POST, Method::PUT, Method::DELETE, Method::OPTIONS])
                .allow_headers([axum::http::header::ACCEPT, axum::http::header::AUTHORIZATION, axum::http::header::CONTENT_TYPE])
                .allow_credentials(true)
        )
        .nest_service("/uploads", ServeDir::new("uploads"));

    Ok(app)
}

fn auth_routes(app_state: AppState) -> Router {
    Router::new()
        .route("/login", post(login))
        .route("/register", post(register))
        .route("/change-password", post(change_password))
        .route("/logout", post(logout))
        .with_state(app_state)
}

fn api_routes(app_state: AppState) -> Router {
    Router::new()
        .route("/user/:username", get(get_user_profile))
        .route("/balance/:account_number", get(get_balance))
        .route("/history/:account_number", get(get_history))
        .route("/transactions/transfer", post(transfer))
        .route("/upload", post(upload_profile_image))
        .route_layer(axum::middleware::from_extractor_with_state::<AuthUser, AppState>(app_state.clone()))
        .with_state(app_state)
}