package com.project.artconnect.util;

import com.project.artconnect.util.ConnectionManager.UserRole;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Utility class to handle user authentication and role-based access switching.
 * Maps user IDs/emails to their roles based on the User_ table type_user field.
 */
public class UserSwitcher {
    
    /**
     * Maps type_user values from database to UserRole enum.
     * 
     * @param typeUser The type_user value from User_ table
     * @return The corresponding UserRole, or MEMBER as default
     */
    public static UserRole mapTypeToRole(String typeUser) {
        if (typeUser == null) {
            return UserRole.MEMBER;
        }
        
        return switch (typeUser.toLowerCase()) {
            case "admin" -> UserRole.ADMIN;
            case "artist" -> UserRole.ARTIST;
            case "gallery_owner" -> UserRole.GALLERY_OWNER;
            case "member", "collector", "enthusiast" -> UserRole.MEMBER;
            default -> UserRole.MEMBER;
        };
    }
    
    /**
     * Find a user by ID and return their role.
     * 
     * @param userId The user ID to look up
     * @return The UserRole for this user, or null if user not found
     * @throws SQLException if database access fails
     */
    public static UserRole findUserRoleById(Long userId) throws SQLException {
        String query = "SELECT type_user FROM User_ WHERE user_id = ?";
        
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String typeUser = rs.getString("type_user");
                    return mapTypeToRole(typeUser);
                }
            }
        }
        
        return null; // User not found
    }
    
    /**
     * Find a user by email and return their role.
     * Note: This assumes User_ table has email field. Adjust query if schema differs.
     * 
     * @param email The user email to look up
     * @return The UserRole for this user, or null if user not found
     * @throws SQLException if database access fails
     */
    public static UserRole findUserRoleByEmail(String email) throws SQLException {
        // Adjust query if User_ table doesn't have email field
        // This is a placeholder - may need to join with other tables
        String query = "SELECT type_user FROM User_ WHERE user_id IN (SELECT user_id FROM Community) LIMIT 1";
        
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String typeUser = rs.getString("type_user");
                    return mapTypeToRole(typeUser);
                }
            }
        }
        
        return null; // User not found
    }
    
    /**
     * Switch to a user by ID. Sets the appropriate role in ConnectionManager.
     * 
     * @param userId The user ID to switch to
     * @return The UserRole that was set, or null if user not found
     * @throws SQLException if database access fails
     */
    public static UserRole switchToUserId(Long userId) throws SQLException {
        UserRole role = findUserRoleById(userId);
        
        if (role != null) {
            ConnectionManager.setUserRole(role);
            ConnectionManager.setCurrentUserId(userId);
        }
        
        return role;
    }
    
    /**
     * Switch to admin role.
     */
    public static void switchToAdmin() {
        ConnectionManager.setUserRole(UserRole.ADMIN);
        ConnectionManager.setCurrentUserId(null);
    }
    
    /**
     * Get the current logged-in user role as a readable string.
     * 
     * @return A user-friendly description of the current role
     */
    public static String getCurrentRoleDisplayName() {
        UserRole role = ConnectionManager.getUserRole();
        return switch (role) {
            case ADMIN -> "Administrator";
            case ARTIST -> "Artist";
            case GALLERY_OWNER -> "Gallery Owner";
            case MEMBER -> "Community Member";
        };
    }
}
