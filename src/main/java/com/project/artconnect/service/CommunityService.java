package com.project.artconnect.service;

import com.project.artconnect.model.AppUser;
import com.project.artconnect.model.Review;
import java.util.List;
import java.util.Optional;

public interface CommunityService {
    List<AppUser> getAllMembers();

    Optional<AppUser> getMemberByName(String name);

    List<Review> getReviewsByMember(AppUser member);

    default void createMember(AppUser member) {
        // Optional operation for non-JDBC implementations.
    }

    default void updateMember(AppUser member) {
        // Optional operation for non-JDBC implementations.
    }

    default void deleteMember(Long userId) {
        // Optional operation for non-JDBC implementations.
    }
}
