package com.project.artconnect.util;

import com.project.artconnect.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class to manage JDBC connections with role-based access support.
 */
public class ConnectionManager {
    
    /**
     * Enum for user roles that map to database role-based users.
     */
    public enum UserRole {
        ADMIN(DatabaseConfig.ADMIN_USER, DatabaseConfig.ADMIN_PASSWORD),
        ARTIST(DatabaseConfig.ARTIST_USER, DatabaseConfig.ARTIST_PASSWORD),
        GALLERY_OWNER(DatabaseConfig.GALLERY_OWNER_USER, DatabaseConfig.GALLERY_OWNER_PASSWORD),
        MEMBER(DatabaseConfig.MEMBER_USER, DatabaseConfig.MEMBER_PASSWORD);
        
        private final String username;
        private final String password;
        
        UserRole(String username, String password) {
            this.username = username;
            this.password = password;
        }
        
        public String getUsername() {
            return username;
        }
        
        public String getPassword() {
            return password;
        }
    }
    
    // Thread-local storage for the current user's role
    private static final ThreadLocal<UserRole> currentRole = ThreadLocal.withInitial(() -> UserRole.ADMIN);
    private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();

    /**
     * Set the current user's role for the thread.
     * Subsequent getConnection() calls will use this role until changed.
     * 
     * @param role The UserRole to use for connections
     */
    public static void setUserRole(UserRole role) {
        currentRole.set(role);
    }
    
    /**
     * Get the current user's role.
     * 
     * @return The current UserRole
     */
    public static UserRole getUserRole() {
        return currentRole.get();
    }
    
    /**
     * Reset to default role (ADMIN). Should be called in finally blocks or on logout.
     */
    public static void resetRole() {
        currentRole.remove();
        currentUserId.remove();
    }

    public static void setCurrentUserId(Long userId) {
        currentUserId.set(userId);
    }

    public static Long getCurrentUserId() {
        return currentUserId.get();
    }

    /**
     * Provides a connection to the MySQL database using the current role's credentials.
     * Defaults to ADMIN role if none has been set.
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        UserRole role = currentRole.get();
        return DriverManager.getConnection(DatabaseConfig.URL, role.getUsername(), role.getPassword());
    }
    
    /**
     * Provides a connection using a specific role's credentials.
     * Does not change the thread-local role setting.
     * 
     * @param role The UserRole to use for this connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection(UserRole role) throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.URL, role.getUsername(), role.getPassword());
    }
}
