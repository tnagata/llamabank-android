use axum::{
    http::StatusCode,
    response::{IntoResponse, Response},
    Json,
};
use serde_json::json;
use std::fmt;

/// アプリケーション全体で使用するカスタムエラー型
#[derive(Debug)]
pub enum AppError {
    Sqlx(sqlx::Error),
    Io(std::io::Error),
    Jwt(jsonwebtoken::errors::Error),
    Bcrypt(bcrypt::BcryptError),
    Multipart(axum_extra::extract::multipart::MultipartError),
    Migrate(sqlx::migrate::MigrateError),
    BadRequest(String),
    Unauthorized(String),
    NotFound(String),
    InternalServerError(String),
}

/// AppErrorをHTTPレス-ポンスに変換するための実装
impl IntoResponse for AppError {
    fn into_response(self) -> Response {
        let (status, error_message) = match self {
            AppError::Sqlx(e) => {
                tracing::error!("SQLx error: {:?}", e);
                let message = match e {
                    sqlx::Error::RowNotFound => "指定されたリソースが見つかりませんでした。".to_string(),
                    _ => "データベース処理中にエラーが発生しました。".to_string(),
                };
                (StatusCode::INTERNAL_SERVER_ERROR, message)
            }
            AppError::Io(e) => {
                eprintln!("IO error: {:?}", e);
                (StatusCode::INTERNAL_SERVER_ERROR, "ファイルI/Oエラーが発生しました。".to_string())
            }
            AppError::Jwt(_) => (StatusCode::UNAUTHORIZED, "認証トークンが無効です。".to_string()),
            AppError::Bcrypt(_) => (StatusCode::INTERNAL_SERVER_ERROR, "パスワードのハッシュ化に失敗しました。".to_string()),
            AppError::Multipart(e) => {
                eprintln!("Multipart error: {:?}", e);
                (StatusCode::BAD_REQUEST, "マルチパートリクエストの処理に失敗しました。".to_string())
            }
            AppError::Migrate(e) => {
                tracing::error!("Database migration error: {:?}", e);
                (StatusCode::INTERNAL_SERVER_ERROR, "データベースの初期化に失敗しました。".to_string())
            }
            AppError::BadRequest(msg) => (StatusCode::BAD_REQUEST, msg),
            AppError::Unauthorized(msg) => (StatusCode::UNAUTHORIZED, msg),
            AppError::NotFound(msg) => (StatusCode::NOT_FOUND, msg),
            AppError::InternalServerError(msg) => (StatusCode::INTERNAL_SERVER_ERROR, msg),
        };

        let body = Json(json!({ "error": error_message }));
        (status, body).into_response()
    }
}

/// 各種エラーからAppErrorへの変換
impl From<sqlx::Error> for AppError {
    fn from(e: sqlx::Error) -> Self {
        AppError::Sqlx(e)
    }
}

impl From<std::io::Error> for AppError {
    fn from(e: std::io::Error) -> Self {
        AppError::Io(e)
    }
}

impl From<jsonwebtoken::errors::Error> for AppError {
    fn from(e: jsonwebtoken::errors::Error) -> Self {
        AppError::Jwt(e)
    }
}

impl From<bcrypt::BcryptError> for AppError {
    fn from(e: bcrypt::BcryptError) -> Self {
        AppError::Bcrypt(e)
    }
}

impl From<axum_extra::extract::multipart::MultipartError> for AppError {
    fn from(e: axum_extra::extract::multipart::MultipartError) -> Self {
        AppError::Multipart(e)
    }
}

impl From<sqlx::migrate::MigrateError> for AppError {
    fn from(e: sqlx::migrate::MigrateError) -> Self {
        AppError::Migrate(e)
    }
}

/// AppErrorにDisplayトレイトを実装
impl fmt::Display for AppError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            AppError::Sqlx(e) => write!(f, "Database error: {}", e),
            AppError::Io(e) => write!(f, "IO error: {}", e),
            AppError::Jwt(e) => write!(f, "JWT error: {}", e),
            AppError::Bcrypt(e) => write!(f, "Bcrypt error: {}", e),
            AppError::Multipart(e) => write!(f, "Multipart error: {}", e),
            AppError::Migrate(e) => write!(f, "Database migration error: {}", e),
            AppError::BadRequest(msg) => write!(f, "Bad Request: {}", msg),
            AppError::Unauthorized(msg) => write!(f, "Unauthorized: {}", msg),
            AppError::NotFound(msg) => write!(f, "Not Found: {}", msg),
            AppError::InternalServerError(msg) => write!(f, "Internal Server Error: {}", msg),
        }
    }
}

/// AppErrorにErrorトレイトを実装
impl std::error::Error for AppError {
    fn source(&self) -> Option<&(dyn std::error::Error + 'static)> {
        match self {
            AppError::Sqlx(e) => Some(e),
            AppError::Io(e) => Some(e),
            AppError::Jwt(e) => Some(e),
            AppError::Bcrypt(e) => Some(e),
            AppError::Multipart(e) => Some(e),
            _ => None,
        }
    }
}