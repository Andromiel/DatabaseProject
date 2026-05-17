package com.project.artconnect.persistence;

import com.project.artconnect.dao.AppUserDao;
import com.project.artconnect.model.AppUser;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation for AppUserDao (previously CommunityMemberDao).
 */
public class JdbcAppUserDao implements AppUserDao {

    @Override
    public Optional<AppUser> findById(Long id) {
        String query = "SELECT u.user_id, u.first_name, u.last_name, u.type_user, c.community_id FROM Community c " +
                  "JOIN User_ u ON c.user_id = u.user_id WHERE c.community_id = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    AppUser member = mapResultSetToMember(rs);
                    return Optional.of(member);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding app user by ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public List<AppUser> findAll() {
        List<AppUser> members = new ArrayList<>();
        String query = "SELECT u.user_id, u.first_name, u.last_name, u.type_user, c.community_id FROM Community c " +
                  "INNER JOIN User_ u ON c.user_id = u.user_id";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                AppUser member = mapResultSetToMember(rs);
                members.add(member);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all app users: " + e.getMessage());
        }
        
        return members;
    }

    @Override
    public void save(AppUser user) {
        String userQuery = "INSERT INTO User_ (user_id, type_user, first_name, last_name) VALUES (?, ?, ?, ?)";
        String communityQuery = "INSERT INTO Community (community_id, user_id) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection()) {
            Long userId;
            if (user.getUserId() != null) {
                userId = user.getUserId();
            } else {
                userId = nextUserId(conn);
            }

            Long communityId;
            if (user.getCommunityId() != null) {
                communityId = user.getCommunityId();
            } else {
                communityId = nextCommunityId(conn);
            }

            try (PreparedStatement userStmt = conn.prepareStatement(userQuery)) {
                userStmt.setLong(1, userId);
                userStmt.setString(2, user.getType() != null ? user.getType() : "member");
                userStmt.setString(3, user.getFirstName() != null ? user.getFirstName() : extractFirstName(user.getName()));
                userStmt.setString(4, user.getLastName() != null ? user.getLastName() : extractLastName(user.getName()));
                userStmt.executeUpdate();
            }

            try (PreparedStatement communityStmt = conn.prepareStatement(communityQuery)) {
                communityStmt.setLong(1, communityId);
                communityStmt.setLong(2, userId);
                communityStmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Error saving app user: " + e.getMessage());
        }
    }

    @Override
    public void update(AppUser user) {
        String userQuery = "UPDATE User_ SET type_user = ?, first_name = ?, last_name = ? WHERE user_id = ?";
        String communityQuery = "UPDATE Community SET user_id = ? WHERE community_id = ?";

        try (Connection conn = ConnectionManager.getConnection()) {
            if (user.getUserId() != null) {
                try (PreparedStatement userStmt = conn.prepareStatement(userQuery)) {
                    userStmt.setString(1, user.getType() != null ? user.getType() : "member");
                    userStmt.setString(2, user.getFirstName() != null ? user.getFirstName() : extractFirstName(user.getName()));
                    userStmt.setString(3, user.getLastName() != null ? user.getLastName() : extractLastName(user.getName()));
                    userStmt.setLong(4, user.getUserId());
                    userStmt.executeUpdate();
                }
            }

            if (user.getCommunityId() != null && user.getUserId() != null) {
                try (PreparedStatement communityStmt = conn.prepareStatement(communityQuery)) {
                    communityStmt.setLong(1, user.getUserId());
                    communityStmt.setLong(2, user.getCommunityId());
                    communityStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error updating app user: " + e.getMessage());
        }
    }

    @Override
    public void delete(Long userId) {
        String query = "DELETE FROM User_ WHERE user_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting app user: " + e.getMessage());
        }
    }

    private AppUser mapResultSetToMember(ResultSet rs) throws SQLException {
        AppUser member = new AppUser();

        member.setUserId(rs.getLong("user_id"));
        member.setFirstName(rs.getString("first_name"));
        member.setLastName(rs.getString("last_name"));
        member.setType(rs.getString("type_user"));
        member.setCommunityId(rs.getLong("community_id"));
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        member.setName((firstName != null ? firstName : "") + (lastName != null ? " " + lastName : ""));

        return member;
    }

    private long nextUserId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(user_id), 0) + 1 AS next_id FROM User_";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }

    private long nextCommunityId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(community_id), 0) + 1 AS next_id FROM Community";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }

    private String extractFirstName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String[] parts = name.trim().split(" ", 2);
        return parts[0];
    }

    private String extractLastName(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String[] parts = name.trim().split(" ", 2);
        return parts.length > 1 ? parts[1] : "";
    }
}
