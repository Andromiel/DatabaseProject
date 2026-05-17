package com.project.artconnect.dao;

import com.project.artconnect.model.Booking;
import java.util.List;

public interface BookingDao {
    void save(Booking booking);

    List<Booking> findByMemberId(Long userId);
}