package com.project.artconnect.dao;

import com.project.artconnect.model.AppUser;
import java.util.List;
import java.util.Optional;

public interface AppUserDao {
    Optional<AppUser> findById(Long id);

    List<AppUser> findAll();

    void save(AppUser user);

    void update(AppUser user);

    void delete(Long userId);
}
