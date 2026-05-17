package com.project.artconnect.service.impl;

import com.project.artconnect.model.AppUser;
import com.project.artconnect.model.Review;
import com.project.artconnect.service.CommunityService;
import com.project.artconnect.persistence.JdbcAppUserDao;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of CommunityService.
 * Uses JdbcAppUserDao to access the database.
 */
public class JdbcCommunityService implements CommunityService {
    private final JdbcAppUserDao communityMemberDao;

    public JdbcCommunityService() {
        this.communityMemberDao = new JdbcAppUserDao();
    }

    @Override
    public List<AppUser> getAllMembers() {
        return communityMemberDao.findAll();
    }

    @Override
    public Optional<AppUser> getMemberByName(String name) {
        List<AppUser> members = communityMemberDao.findAll();
        return members.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public List<Review> getReviewsByMember(AppUser member) {
        if (member == null) {
            return Collections.emptyList();
        }
        return member.getReviews();
    }

    @Override
    public void createMember(AppUser member) {
        communityMemberDao.save(member);
    }

    @Override
    public void updateMember(AppUser member) {
        communityMemberDao.update(member);
    }

    @Override
    public void deleteMember(Long userId) {
        communityMemberDao.delete(userId);
    }
}
