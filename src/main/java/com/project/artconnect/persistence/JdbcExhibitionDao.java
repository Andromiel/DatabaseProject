package com.project.artconnect.persistence;

import com.project.artconnect.dao.ExhibitionDao;
import com.project.artconnect.model.Exhibition;
import com.project.artconnect.model.Gallery;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for ExhibitionDao.
 */
public class JdbcExhibitionDao implements ExhibitionDao {

    @Override
    public List<Exhibition> findAll() {
        List<Exhibition> exhibitions = new ArrayList<>();
        String query = "SELECT e.*, g.name AS gallery_name, g.street AS gallery_street, g.rating AS gallery_rating " +
                      "FROM Exhibition e JOIN Gallery g ON e.gallery_id = g.gallery_id";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Exhibition exhibition = mapResultSetToExhibition(rs);
                exhibitions.add(exhibition);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all exhibitions: " + e.getMessage());
        }
        
        return exhibitions;
    }

    @Override
    public void save(Exhibition exhibition) {
        String query = "INSERT INTO Exhibition (exhibition_id, title, start_date, theme, gallery_id) " +
                      "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, nextId(conn));
            pstmt.setString(2, exhibition.getTitle());
            
            if (exhibition.getStartDate() != null) {
                pstmt.setDate(3, java.sql.Date.valueOf(exhibition.getStartDate()));
            } else {
                pstmt.setNull(3, java.sql.Types.DATE);
            }
            
            pstmt.setString(4, exhibition.getTheme());
            pstmt.setLong(5, resolveGalleryId(conn, exhibition));
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving exhibition: " + e.getMessage());
        }
    }

    @Override
    public void update(Exhibition exhibition) {
        String query = "UPDATE Exhibition SET start_date = ?, theme = ?, gallery_id = ? WHERE title = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (exhibition.getStartDate() != null) {
                pstmt.setDate(1, java.sql.Date.valueOf(exhibition.getStartDate()));
            } else {
                pstmt.setNull(1, java.sql.Types.DATE);
            }
            
            pstmt.setString(2, exhibition.getTheme());
            pstmt.setLong(3, resolveGalleryId(conn, exhibition));
            pstmt.setString(4, exhibition.getTitle());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating exhibition: " + e.getMessage());
        }
    }

    @Override
    public void delete(String title) {
        String query = "DELETE FROM Exhibition WHERE title = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, title);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting exhibition: " + e.getMessage());
        }
    }

    private Exhibition mapResultSetToExhibition(ResultSet rs) throws SQLException {
        Exhibition exhibition = new Exhibition();
        
        exhibition.setExhibitionId(rs.getLong("exhibition_id"));
        exhibition.setTitle(rs.getString("title"));
        
        java.sql.Date sqlDate = rs.getDate("start_date");
        if (sqlDate != null) {
            exhibition.setStartDate(sqlDate.toLocalDate());
        }
        
        exhibition.setTheme(rs.getString("theme"));

        Gallery gallery = new Gallery();
        gallery.setGalleryId(rs.getLong("gallery_id"));
        gallery.setName(rs.getString("gallery_name"));
        gallery.setAddress(rs.getString("gallery_street"));
        gallery.setRating(rs.getDouble("gallery_rating"));
        exhibition.setGallery(gallery);
        
        return exhibition;
    }

    private long resolveGalleryId(Connection conn, Exhibition exhibition) throws SQLException {
        if (exhibition.getGalleryId() != null) {
            return exhibition.getGalleryId();
        }

        String galleryName = exhibition.getGallery() != null ? exhibition.getGallery().getName() : null;
        if (galleryName != null && !galleryName.isBlank()) {
            String query = "SELECT gallery_id FROM Gallery WHERE name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, galleryName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("gallery_id");
                    }
                }
            }
        }

        String fallbackQuery = "SELECT gallery_id FROM Gallery ORDER BY gallery_id LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(fallbackQuery)) {
            if (rs.next()) {
                return rs.getLong("gallery_id");
            }
        }
        throw new SQLException("No gallery found for exhibition");
    }

    private long nextId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(exhibition_id), 0) + 1 AS next_id FROM Exhibition";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }
}
