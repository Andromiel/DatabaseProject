package com.project.artconnect.config;

/**
 * Database configuration constants.
 * Supports role-based access via role-specific user accounts.
 * TODO: Update passwords and host as needed.
 */
public class DatabaseConfig {
    public static final String URL = "jdbc:mysql://localhost:3306/artconnect";
    
    // Default admin user (used for initialization and admin tasks)
    public static final String ADMIN_USER = "app_admin";
    public static final String ADMIN_PASSWORD = "admin_password";
    
    // Role-based users
    public static final String ARTIST_USER = "artist_user";
    public static final String ARTIST_PASSWORD = "artist_password";
    
    public static final String GALLERY_OWNER_USER = "gallery_owner_user";
    public static final String GALLERY_OWNER_PASSWORD = "gallery_owner_password";
    
    public static final String MEMBER_USER = "member_user";
    public static final String MEMBER_PASSWORD = "member_password";
    
    // Legacy: single user for backward compatibility
    public static final String USER = "root";
    public static final String PASSWORD = "password"; // CHANGE ME
}
