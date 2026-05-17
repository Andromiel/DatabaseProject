package com.project.artconnect.service.impl;

import com.project.artconnect.model.Workshop;
import com.project.artconnect.model.Booking;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.AppUser;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.service.ArtistService;
import java.util.*;

public class InMemoryWorkshopService implements WorkshopService {
    private final Map<String, Workshop> workshops = new LinkedHashMap<>();

    public InMemoryWorkshopService() {
    }

    public void initData(WorkshopService workshopService, ArtistService artistService) {
        workshops.clear();

        if (workshopService == null) {
            return;
        }

        for (Workshop workshop : workshopService.getAllWorkshops()) {
            Artist instructor = workshop.getInstructor();
            if (instructor != null && artistService != null) {
                Artist linkedArtist = artistService.getArtistByName(instructor.getName()).orElse(instructor);
                workshop.setInstructor(linkedArtist);
            }
            workshops.put(workshop.getTitle(), workshop);
        }
    }

    @Override
    public List<Workshop> getAllWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    @Override
    public Optional<Workshop> getWorkshopByTitle(String title) {
        return Optional.ofNullable(workshops.get(title));
    }

    @Override
    public void bookWorkshop(Workshop workshop, AppUser member) {
        if (workshop == null || member == null)
            return;
        Booking b = new Booking(workshop, member);
        member.addBooking(b);
    }

    @Override
    public List<Booking> getBookingsByMember(AppUser member) {
        if (member == null)
            return Collections.emptyList();
        return member.getBookings();
    }

    @Override
    public void deleteWorkshop(String title) {
        if (title != null) {
            workshops.remove(title);
        }
    }
}
