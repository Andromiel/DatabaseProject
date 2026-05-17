package com.project.artconnect.persistence;

import com.project.artconnect.dao.WorkshopDao;
import com.project.artconnect.model.Workshop;
import com.project.artconnect.model.Artist;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation for WorkshopDao.
 */
public class JdbcWorkshopDao implements WorkshopDao {

    @Override
    public Optional<Workshop> findById(Long id) {
        String query = "SELECT w.*, ar.first_name, ar.last_name FROM Workshop w " +
                      "LEFT JOIN Artist ar ON w.artist_id = ar.artist_id " +
                      "WHERE w.workshop_id = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Workshop workshop = mapResultSetToWorkshop(rs);
                    return Optional.of(workshop);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding workshop by ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public List<Workshop> findAll() {
        List<Workshop> workshops = new ArrayList<>();
        String query = "SELECT w.*, ar.first_name, ar.last_name FROM Workshop w " +
                      "LEFT JOIN Artist ar ON w.artist_id = ar.artist_id";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Workshop workshop = mapResultSetToWorkshop(rs);
                workshops.add(workshop);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all workshops: " + e.getMessage());
        }
        
        return workshops;
    }

    @Override
    public void save(Workshop workshop) {
        String query = "INSERT INTO Workshop (workshop_id, title, date_, price, level, artist_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, nextId(conn));
            pstmt.setString(2, workshop.getTitle());

            if (workshop.getDate() != null) {
                pstmt.setDate(3, java.sql.Date.valueOf(workshop.getDate().toLocalDate()));
            } else {
                pstmt.setNull(3, java.sql.Types.DATE);
            }

            pstmt.setDouble(4, workshop.getPrice());
            pstmt.setString(5, workshop.getLevel());
            pstmt.setLong(6, resolveArtistId(conn, workshop));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving workshop: " + e.getMessage());
        }
    }

    @Override
    public void update(Workshop workshop) {
        String query = "UPDATE Workshop SET date_ = ?, price = ?, level = ?, artist_id = ? WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            if (workshop.getDate() != null) {
                pstmt.setDate(1, java.sql.Date.valueOf(workshop.getDate().toLocalDate()));
            } else {
                pstmt.setNull(1, java.sql.Types.DATE);
            }

            pstmt.setDouble(2, workshop.getPrice());
            pstmt.setString(3, workshop.getLevel());
            pstmt.setLong(4, resolveArtistId(conn, workshop));
            pstmt.setString(5, workshop.getTitle());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating workshop: " + e.getMessage());
        }
    }

    @Override
    public void delete(String title) {
        String query = "DELETE FROM Workshop WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, title);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting workshop: " + e.getMessage());
        }
    }

    private Workshop mapResultSetToWorkshop(ResultSet rs) throws SQLException {
        Workshop workshop = new Workshop();
        
        workshop.setWorkshopId(rs.getLong("workshop_id"));
        workshop.setTitle(rs.getString("title"));
        
        java.sql.Date sqlDate = rs.getDate("date_");
        if (sqlDate != null) {
            workshop.setDate(sqlDate.toLocalDate().atStartOfDay());
        }
        
        workshop.setPrice(rs.getDouble("price"));
        workshop.setLevel(rs.getString("level"));
        workshop.setArtistId(rs.getLong("artist_id"));
        
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        if (firstName != null || lastName != null) {
            Artist artist = new Artist();
            artist.setName((firstName != null ? firstName : "") + (lastName != null ? " " + lastName : ""));
            workshop.setInstructor(artist);
        }
        
        return workshop;
    }

    private long nextId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(workshop_id), 0) + 1 AS next_id FROM Workshop";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }

    private long resolveArtistId(Connection conn, Workshop workshop) throws SQLException {
        if (workshop.getArtistId() != null) {
            return workshop.getArtistId();
        }

        String artistName = workshop.getInstructor() != null ? workshop.getInstructor().getName() : null;
        if (artistName != null && !artistName.isBlank()) {
            String[] parts = artistName.trim().split(" ", 2);
            String firstName = parts[0];
            String lastName = parts.length > 1 ? parts[1] : "";
            String query = "SELECT artist_id FROM Artist WHERE first_name = ? AND last_name = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, firstName);
                pstmt.setString(2, lastName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getLong("artist_id");
                    }
                }
            }
        }
        throw new SQLException("No artist found for workshop instructor");
    }
}
