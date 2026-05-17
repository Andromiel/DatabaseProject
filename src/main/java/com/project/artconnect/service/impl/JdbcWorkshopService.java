package com.project.artconnect.service.impl;

import com.project.artconnect.model.Workshop;
import com.project.artconnect.model.Booking;
import com.project.artconnect.model.AppUser;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.persistence.JdbcBookingDao;
import com.project.artconnect.persistence.JdbcWorkshopDao;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of WorkshopService.
 * Uses JdbcWorkshopDao to access the database.
 */
public class JdbcWorkshopService implements WorkshopService {
    private final JdbcWorkshopDao workshopDao;
    private final JdbcBookingDao bookingDao;

    public JdbcWorkshopService() {
        this.workshopDao = new JdbcWorkshopDao();
        this.bookingDao = new JdbcBookingDao();
    }

    @Override
    public List<Workshop> getAllWorkshops() {
        return workshopDao.findAll();
    }

    @Override
    public Optional<Workshop> getWorkshopByTitle(String title) {
        List<Workshop> workshops = workshopDao.findAll();
        return workshops.stream()
                .filter(w -> w.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }

    @Override
    public void bookWorkshop(Workshop workshop, AppUser member) {
        if (workshop == null || member == null) {
            return;
        }
        Booking booking = new Booking(workshop, member);
        bookingDao.save(booking);
    }

    @Override
    public List<Booking> getBookingsByMember(AppUser member) {
        if (member == null) {
            return Collections.emptyList();
        }
        return bookingDao.findByMemberId(member.getUserId());
    }

    @Override
    public void createWorkshop(Workshop workshop) {
        workshopDao.save(workshop);
    }

    @Override
    public void updateWorkshop(Workshop workshop) {
        workshopDao.update(workshop);
    }

    @Override
    public void deleteWorkshop(String title) {
        workshopDao.delete(title);
    }
}
