package com.project.artconnect.persistence;

import com.project.artconnect.dao.ArtistDao;
import com.project.artconnect.model.Artist;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for ArtistDao.
 */
public class JdbcArtistDao implements ArtistDao {

    @Override
    public List<Artist> findAll() {
        List<Artist> artists = new ArrayList<>();
        String query = "SELECT * FROM Artist";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Artist artist = mapResultSetToArtist(rs);
                artists.add(artist);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all artists: " + e.getMessage());
        }
        
        return artists;
    }

    @Override
    public void save(Artist artist) {
        String query = "INSERT INTO Artist (artist_id, first_name, last_name, email, birth_year, city) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, nextId(conn));
            
            pstmt.setString(2, getFirstName(artist.getName()));
            pstmt.setString(3, getLastName(artist.getName()));
            pstmt.setString(4, artist.getContactEmail());
            if (artist.getBirthYear() != null) {
                pstmt.setInt(5, artist.getBirthYear());
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }
            pstmt.setString(6, artist.getCity());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving artist: " + e.getMessage());
        }
    }

    @Override
    public void update(Artist artist) {
        String query = "UPDATE Artist SET email = ?, birth_year = ?, city = ? WHERE first_name = ? AND last_name = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, artist.getContactEmail());
            if (artist.getBirthYear() != null) {
                pstmt.setInt(2, artist.getBirthYear());
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }
            pstmt.setString(3, artist.getCity());
            pstmt.setString(4, getFirstName(artist.getName()));
            pstmt.setString(5, getLastName(artist.getName()));
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating artist: " + e.getMessage());
        }
    }

    @Override
    public void delete(String artistName) {
        String query = "DELETE FROM Artist WHERE first_name = ? AND last_name = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, getFirstName(artistName));
            pstmt.setString(2, getLastName(artistName));
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting artist: " + e.getMessage());
        }
    }

    @Override
    public List<Artist> findByCity(String city) {
        List<Artist> artists = new ArrayList<>();
        String query = "SELECT * FROM Artist WHERE city = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, city);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Artist artist = mapResultSetToArtist(rs);
                    artists.add(artist);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding artists by city: " + e.getMessage());
        }
        
        return artists;
    }

    private Artist mapResultSetToArtist(ResultSet rs) throws SQLException {
        Artist artist = new Artist();
        artist.setArtistId(rs.getLong("artist_id"));
        
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        artist.setName((firstName != null ? firstName : "") + (lastName != null ? " " + lastName : ""));
        
        artist.setContactEmail(rs.getString("email"));
        artist.setBirthYear(rs.getInt("birth_year"));
        artist.setCity(rs.getString("city"));
        artist.setActive(true);
        
        return artist;
    }

    private String getFirstName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return "";
        }
        String[] parts = fullName.trim().split(" ", 2);
        return parts[0];
    }

    private String getLastName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return "";
        }
        String[] parts = fullName.trim().split(" ", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    private long nextId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(artist_id), 0) + 1 AS next_id FROM Artist";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }
}
