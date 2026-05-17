package com.project.artconnect.service.impl;

import com.project.artconnect.model.AppUser;
import com.project.artconnect.model.Review;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.service.CommunityService;
import com.project.artconnect.service.ArtworkService;
import java.util.*;

public class InMemoryCommunityService implements CommunityService {
    private final Map<String, AppUser> members = new LinkedHashMap<>();

    public InMemoryCommunityService() {
    }

    public void initData(CommunityService communityService, ArtworkService artworkService) {
        members.clear();

        if (communityService == null) {
            return;
        }

        for (AppUser member : communityService.getAllMembers()) {
            if ((member.getName() == null || member.getName().isBlank())
                    && (member.getFirstName() != null || member.getLastName() != null)) {
                String firstName = member.getFirstName() != null ? member.getFirstName() : "";
                String lastName = member.getLastName() != null ? member.getLastName() : "";
                member.setName((firstName + " " + lastName).trim());
            }
            members.put(member.getName(), member);
        }

        if (artworkService == null) {
            return;
        }

        List<Artwork> artworks = artworkService.getAllArtworks();
        if (!artworks.isEmpty() && !members.isEmpty()) {
            int index = 0;
            for (AppUser member : members.values()) {
                Artwork artwork = artworks.get(index % artworks.size());
                addReview(member, artwork, 5, "Imported from database data.");
                index++;
            }
        }
    }

    private void addReview(AppUser member, Artwork artwork, int rating, String comment) {
        if (member == null || artwork == null)
            return;
        Review r = new Review(member, artwork, rating, comment);
        member.getReviews().add(r);
    }

    @Override
    public List<AppUser> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    @Override
    public Optional<AppUser> getMemberByName(String name) {
        return Optional.ofNullable(members.get(name));
    }

    @Override
    public List<Review> getReviewsByMember(AppUser member) {
        if (member == null)
            return Collections.emptyList();
        return member.getReviews();
    }

    @Override
    public void deleteMember(Long userId) {
        if (userId == null) {
            return;
        }
        members.values().removeIf(member -> userId.equals(member.getUserId()));
    }
}
