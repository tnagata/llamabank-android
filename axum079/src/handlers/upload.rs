use axum::{extract::State, Json};
use axum_extra::extract::Multipart;
use std::path::PathBuf;
use tokio::fs::File;
use tokio::io::AsyncWriteExt;
use crate::middleware::auth::AuthUser;
use crate::models::User;
use crate::AppState;
use crate::error::AppError;
use uuid::Uuid;
use std::ffi::OsStr;

pub async fn upload_profile_image(
    State(app_state): State<AppState>,
    AuthUser(user): AuthUser,
    mut multipart: Multipart,
) -> Result<Json<serde_json::Value>, AppError> {
    
    // Check if user exists and get current image path (to delete later)
    let current_user = sqlx::query_as::<_, User>("SELECT * FROM users WHERE id = $1")
        .bind(user.id)
        .fetch_one(&*app_state.db_pool).await?;

    let upload_dir = PathBuf::from("uploads");
    if !upload_dir.exists() {
        tokio::fs::create_dir_all(&upload_dir).await?;
    }

    let mut new_file_name_string = String::new();

    while let Some(field) = multipart.next_field().await? {
        if field.name() == Some("image") {
            let file_name = field.file_name().unwrap_or("unknown.jpg").to_string();
            let extension = std::path::Path::new(&file_name)
                .extension()
                .and_then(OsStr::to_str)
                .unwrap_or("jpg"); // Default to jpg if no extension? Go uses filepath.Ext(handler.Filename)

            let data = field.bytes().await?;

            // Simple Magic Bytes Check
            if data.len() < 512 {
                 return Err(AppError::BadRequest("File too small".to_string()));
            }
            
            // Go uses http.DetectContentType(buffer).
            // Minimal check:
            let _content_type = if data.starts_with(&[0xFF, 0xD8, 0xFF]) {
                "image/jpeg"
            } else if data.starts_with(&[0x89, 0x50, 0x4E, 0x47]) {
                "image/png"
            } else {
                 return Err(AppError::BadRequest("Invalid file type. Please upload a JPEG or PNG file.".to_string()));
            };

            let uuid_name = Uuid::new_v4().to_string();
            let new_name = format!("{}.{}", uuid_name, extension);
            let file_path = upload_dir.join(&new_name);

            let mut file = File::create(&file_path).await?;
            file.write_all(&data).await?;

            new_file_name_string = new_name;
            
            // Delete old image if exists
            if let Some(old_path_str) = current_user.profile_image_path {
                if !old_path_str.is_empty() {
                     let old_file_path = upload_dir.join(old_path_str);
                     if old_file_path.exists() {
                         let _ = tokio::fs::remove_file(old_file_path).await;
                     }
                }
            }

            // Update database
            sqlx::query("UPDATE users SET profile_image_path = $1 WHERE id = $2")
                .bind(&new_file_name_string)
                .bind(user.id)
                .execute(&*app_state.db_pool).await?;
            
            // Only process one "image" field
            break;
        }
    }
    
    if new_file_name_string.is_empty() {
         return Err(AppError::BadRequest("Failed to upload image. 'image' field missing.".to_string()));
    }

    Ok(Json(serde_json::json!({
        "message": "Image uploaded successfully",
        "filePath": new_file_name_string
    })))
}