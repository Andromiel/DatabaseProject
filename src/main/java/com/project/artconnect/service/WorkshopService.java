package com.project.artconnect.service;

import com.project.artconnect.model.Workshop;
import com.project.artconnect.model.Booking;
import com.project.artconnect.model.AppUser;
import java.util.List;
import java.util.Optional;

public interface WorkshopService {
    List<Workshop> getAllWorkshops();

    Optional<Workshop> getWorkshopByTitle(String title);

    void bookWorkshop(Workshop workshop, AppUser member);

    List<Booking> getBookingsByMember(AppUser member);

    default void createWorkshop(Workshop workshop) {
        // Optional operation for non-JDBC implementations.
    }

    default void updateWorkshop(Workshop workshop) {
        // Optional operation for non-JDBC implementations.
    }

    default void deleteWorkshop(String title) {
        // Optional operation for non-JDBC implementations.
    }
}
