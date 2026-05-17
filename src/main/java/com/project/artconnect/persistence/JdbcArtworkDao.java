package com.project.artconnect.persistence;

import com.project.artconnect.dao.ArtworkDao;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Artist;
import com.project.artconnect.util.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for ArtworkDao.
 */
public class JdbcArtworkDao implements ArtworkDao {

    @Override
    public List<Artwork> findAll() {
        List<Artwork> artworks = new ArrayList<>();
        String query = "SELECT a.*, ar.first_name, ar.last_name, g.name AS gallery_name FROM Artwork a " +
                      "LEFT JOIN Artist ar ON a.artist_id = ar.artist_id " +
                      "LEFT JOIN Gallery g ON a.gallery_id = g.gallery_id";
        
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Artwork artwork = mapResultSetToArtwork(rs);
                artworks.add(artwork);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all artworks: " + e.getMessage());
        }
        
        return artworks;
    }

    @Override
    public void save(Artwork artwork) {
        String query = "INSERT INTO Artwork (artwork_id, title, type, price, status, artist_id, gallery_id) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setLong(1, nextId(conn));
            pstmt.setString(2, artwork.getTitle());
            pstmt.setString(3, artwork.getType());
            pstmt.setDouble(4, artwork.getPrice());
            pstmt.setString(5, artwork.getStatus() != null ? artwork.getStatus().toString() : "FOR_SALE");
            pstmt.setLong(6, resolveArtistId(conn, artwork));
            pstmt.setLong(7, resolveGalleryId(conn, artwork));
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving artwork: " + e.getMessage());
        }
    }

    @Override
    public void update(Artwork artwork) {
        String query = "UPDATE Artwork SET type = ?, price = ?, status = ?, artist_id = ?, gallery_id = ? WHERE title = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, artwork.getType());
            pstmt.setDouble(2, artwork.getPrice());
            pstmt.setString(3, artwork.getStatus() != null ? artwork.getStatus().toString() : "FOR_SALE");
            pstmt.setLong(4, resolveArtistId(conn, artwork));
            pstmt.setLong(5, resolveGalleryId(conn, artwork));
            pstmt.setString(6, artwork.getTitle());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating artwork: " + e.getMessage());
        }
    }

    @Override
    public void delete(String title) {
        String query = "DELETE FROM Artwork WHERE title = ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, title);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting artwork: " + e.getMessage());
        }
    }

    @Override
    public List<Artwork> findByArtistName(String artistName) {
        List<Artwork> artworks = new ArrayList<>();
        String query = "SELECT a.*, ar.first_name, ar.last_name FROM Artwork a " +
                      "JOIN Artist ar ON a.artist_id = ar.artist_id " +
                      "WHERE CONCAT(ar.first_name, ' ', ar.last_name) LIKE ?";
        
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + artistName + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Artwork artwork = mapResultSetToArtwork(rs);
                    artworks.add(artwork);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding artworks by artist: " + e.getMessage());
        }
        
        return artworks;
    }

    private Artwork mapResultSetToArtwork(ResultSet rs) throws SQLException {
        Artwork artwork = new Artwork();
        
        artwork.setArtworkId(rs.getLong("artwork_id"));
        artwork.setTitle(rs.getString("title"));
        artwork.setType(rs.getString("type"));
        artwork.setPrice(rs.getDouble("price"));
        artwork.setArtistId(rs.getLong("artist_id"));
        artwork.setGalleryId(rs.getLong("gallery_id"));
        
        String status = rs.getString("status");
        if (status != null) {
            try {
                artwork.setStatus(Artwork.Status.valueOf(status));
            } catch (IllegalArgumentException e) {
                artwork.setStatus(Artwork.Status.FOR_SALE);
            }
        }
        
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        if (firstName != null || lastName != null) {
            Artist artist = new Artist();
            artist.setName((firstName != null ? firstName : "") + (lastName != null ? " " + lastName : ""));
            artwork.setArtist(artist);
        }

        String galleryName = rs.getString("gallery_name");
        if (galleryName != null) {
            com.project.artconnect.model.Gallery gallery = new com.project.artconnect.model.Gallery();
            gallery.setGalleryId(rs.getLong("gallery_id"));
            gallery.setName(galleryName);
            artwork.setGallery(gallery);
        }
        
        return artwork;
    }

    private Long getArtistId(Connection conn, String artistName) throws SQLException {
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
        return null;
    }

    private long nextId(Connection conn) throws SQLException {
        String query = "SELECT COALESCE(MAX(artwork_id), 0) + 1 AS next_id FROM Artwork";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("next_id");
            }
        }
        return 1L;
    }

    private long resolveGalleryId(Connection conn, Artwork artwork) throws SQLException {
        if (artwork.getGalleryId() != null) {
            return artwork.getGalleryId();
        }

        String galleryName = artwork.getGallery() != null ? artwork.getGallery().getName() : null;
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
        return resolveGalleryIdFallback(conn);
    }

    private long resolveArtistId(Connection conn, Artwork artwork) throws SQLException {
        if (artwork.getArtistId() != null) {
            return artwork.getArtistId();
        }

        if (artwork.getArtist() != null && artwork.getArtist().getName() != null) {
            Long artistId = getArtistId(conn, artwork.getArtist().getName());
            if (artistId != null) {
                return artistId;
            }
        }

        return resolveArtistIdFallback(conn);
    }

    private long resolveGalleryIdFallback(Connection conn) throws SQLException {
        String query = "SELECT gallery_id FROM Gallery ORDER BY gallery_id LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("gallery_id");
            }
        }
        throw new SQLException("No gallery found for artwork");
    }

    private long resolveArtistIdFallback(Connection conn) throws SQLException {
        String query = "SELECT artist_id FROM Artist ORDER BY artist_id LIMIT 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getLong("artist_id");
            }
        }
        throw new SQLException("No artist found for artwork");
    }
}
