package com.project.artconnect.persistence;

import com.project.artconnect.dao.BookingDao;
import com.project.artconnect.model.Booking;
import com.project.artconnect.util.ConnectionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class JdbcBookingDao implements BookingDao {
    @Override
    public void save(Booking booking) {
        String query = "INSERT INTO booking (user_id, workshop_id, date_, payment_status) VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE date_ = VALUES(date_), payment_status = VALUES(payment_status)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, resolveUserId(booking));
            pstmt.setLong(2, resolveWorkshopId(conn, booking));

            if (booking.getBookingDate() != null) {
                pstmt.setDate(3, java.sql.Date.valueOf(booking.getBookingDate().toLocalDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            pstmt.setString(4, booking.getPaymentStatus() != null ? booking.getPaymentStatus() : "PENDING");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error saving booking: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Booking> findByMemberId(Long userId) {
        List<Booking> bookings = new ArrayList<>();
        if (userId == null) {
            return bookings;
        }
        String query = "SELECT b.date_ AS booking_date, b.payment_status, w.title AS workshop_title, w.date_ AS workshop_date, w.price, ar.first_name, ar.last_name " +
                "FROM booking b JOIN Workshop w ON b.workshop_id = w.workshop_id " +
                "LEFT JOIN Artist ar ON w.artist_id = ar.artist_id WHERE b.user_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    com.project.artconnect.model.Workshop workshop = new com.project.artconnect.model.Workshop();
                    workshop.setTitle(rs.getString("workshop_title"));
                    java.sql.Date wDate = rs.getDate("workshop_date");
                    if (wDate != null) {
                        workshop.setDate(wDate.toLocalDate().atStartOfDay());
                    }
                    workshop.setPrice(rs.getDouble("price"));
                    String first = rs.getString("first_name");
                    String last = rs.getString("last_name");
                    if (first != null || last != null) {
                        com.project.artconnect.model.Artist a = new com.project.artconnect.model.Artist();
                        a.setName((first != null ? first : "") + (last != null ? " " + last : ""));
                        workshop.setInstructor(a);
                    }

                    Booking booking = new Booking();
                    booking.setWorkshop(workshop);
                    com.project.artconnect.model.AppUser member = new com.project.artconnect.model.AppUser();
                    member.setUserId(userId);
                    booking.setMember(member);

                    java.sql.Date bDate = rs.getDate("booking_date");
                    if (bDate != null) {
                        booking.setBookingDate(bDate.toLocalDate().atStartOfDay());
                    }
                    booking.setPaymentStatus(rs.getString("payment_status"));
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error finding bookings for member: " + e.getMessage(), e);
        }

        return bookings;
    }

    private long resolveUserId(Booking booking) throws SQLException {
        if (booking.getMember() != null && booking.getMember().getUserId() != null) {
            return booking.getMember().getUserId();
        }
        Long currentUserId = ConnectionManager.getCurrentUserId();
        if (currentUserId != null) {
            return currentUserId;
        }
        throw new SQLException("No current user available for booking");
    }

    private long resolveWorkshopId(Connection conn, Booking booking) throws SQLException {
        if (booking.getWorkshop() == null || booking.getWorkshop().getTitle() == null || booking.getWorkshop().getTitle().isBlank()) {
            throw new SQLException("Workshop title is required for booking");
        }

        String query = "SELECT workshop_id FROM Workshop WHERE title = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, booking.getWorkshop().getTitle());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("workshop_id");
                }
            }
        }
        throw new SQLException("Workshop not found: " + booking.getWorkshop().getTitle());
    }
}