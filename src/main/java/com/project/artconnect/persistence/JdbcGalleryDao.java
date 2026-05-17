package com.project.artconnect.persistence;

import com.project.artconnect.dao.GalleryDao;
import com.project.artconnect.model.Gallery;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation for GalleryDao.
 */
public class JdbcGalleryDao implements GalleryDao {

    @Override
    public Optional<Gallery> findById(Long id) {
        String query = "SELECT g.*, u.first_name AS owner_first_name, u.last_name AS owner_last_name " +
                      "FROM Gallery g JOIN User_ u ON g.user_id = u.user_id WHERE g.gallery_id = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Gallery gallery = mapResultSetToGallery(rs);
                    return Optional.of(gallery);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gallery by ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public List<Gallery> findAll() {
        List<Gallery> galleries = new ArrayList<>();
        String query = "SELECT g.*, u.first_name AS owner_first_name, u.last_name AS owner_last_name " +
                      "FROM Gallery g JOIN User_ u ON g.user_id = u.user_id";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Gallery gallery = mapResultSetToGallery(rs);
                galleries.add(gallery);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all galleries: " + e.getMessage());
        }
        
        return galleries;
    }

    @Override
    public void save(Gallery gallery) {
        String query = "INSERT INTO Gallery (gallery_id, name, street, rating, user_id, city_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, nextId(conn));
            pstmt.setString(2, gallery.getName());
            pstmt.setString(3, gallery.getAddress());
            pstmt.setDouble(4, gallery.getRating());
            pstmt.setLong(5, resolveOwnerId(conn, gallery));
            pstmt.setLong(6, resolveCityId(conn, gallery));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving gallery: " + e.getMessage());
        }
    }

    @Override
    public void update(Gallery gallery) {
        String query = "UPDATE Gallery SET street = ?, rating = ?, user_id = ?, city_id = ? WHERE name = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, gallery.getAddress());
            pstmt.setDouble(2, gallery.getRating());
            pstmt.setLong(3, resolveOwnerId(conn, gallery));
            pstmt.setLong(4, resolveCityId(conn, gallery));
            pstmt.setString(5, gallery.getName());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating gallery: " + e.getMessage());
        }
    }

    @Override
    public void delete(String name) {
        String query = "DELETE FROM Gallery WHERE name = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting gallery: " + e.getMessage());
        }
    }

    private Gallery mapResultSetToGallery(ResultSet rs) throws SQLException {
        Gallery gallery = new Gallery();
        
        gallery.setGalleryId(rs.getLong("gallery_id"));
        gallery.setName(rs.getString("name"));
        gallery.setAddress(rs.getString("street"));
        gallery.setRating(rs.getDouble("rating"));
        gallery.setOwnerUserId(rs.getLong("user_id"));
        gallery.setCityId(rs.getLong("city_id"));
        String ownerFirstName = rs.getString("owner_first_name");
        String ownerLastName = rs.getString("owner_last_name");
        if (ownerFirstName != null || ownerLastName != null) {
            gallery.setOwnerName((ownerFirstName != null ? ownerFirstName : "") +
                    (ownerLastName != null ? " " + ownerLastName : ""));
        }
        
        return gallery;
    }

    private long nextId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(gallery_id), 0) + 1 AS next_id FROM Gallery";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }

    private long resolveOwnerId(Connection conn, Gallery gallery) throws SQLException {
        if (gallery.getOwnerUserId() != null) {
            return gallery.getOwnerUserId();
        }

        String ownerName = gallery.getOwnerName();
        if (ownerName != null && !ownerName.isBlank()) {
            String[] parts = ownerName.trim().split(" ", 2);
            String firstName = parts[0];
            String lastName = parts.length > 1 ? parts[1] : "";
            String query = "SELECT user_id FROM User_ WHERE first_name = ? AND last_name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, firstName);
                pstmt.setString(2, lastName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("user_id");
                    }
                }
            }
        }

        String fallbackQuery = "SELECT user_id FROM User_ ORDER BY user_id LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(fallbackQuery)) {
            if (rs.next()) {
                return rs.getLong("user_id");
            }
        }
        throw new SQLException("No gallery owner user found");
    }

    private long resolveCityId(Connection conn, Gallery gallery) throws SQLException {
        if (gallery.getCityId() != null) {
            return gallery.getCityId();
        }

        String address = gallery.getAddress();
        if (address != null && !address.isBlank()) {
            String query = "SELECT city_id FROM City WHERE name = ?";
            String cityGuess = address.trim();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, cityGuess);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("city_id");
                    }
                }
            }
        }

        String fallbackQuery = "SELECT city_id FROM City ORDER BY city_id LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(fallbackQuery)) {
            if (rs.next()) {
                return rs.getLong("city_id");
            }
        }
        throw new SQLException("No city found");
    }
}
