package com.project.artconnect.service.impl;

import com.project.artconnect.model.Gallery;
import com.project.artconnect.model.Exhibition;
import com.project.artconnect.service.GalleryService;
import com.project.artconnect.persistence.JdbcGalleryDao;
import com.project.artconnect.persistence.JdbcExhibitionDao;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of GalleryService.
 * Uses JdbcGalleryDao to access the database.
 */
public class JdbcGalleryService implements GalleryService {
    private final JdbcGalleryDao galleryDao;
    private final JdbcExhibitionDao exhibitionDao;

    public JdbcGalleryService() {
        this.galleryDao = new JdbcGalleryDao();
        this.exhibitionDao = new JdbcExhibitionDao();
    }

    @Override
    public List<Gallery> getAllGalleries() {
        return galleryDao.findAll();
    }

    @Override
    public Optional<Gallery> getGalleryByName(String name) {
        List<Gallery> galleries = galleryDao.findAll();
        return galleries.stream()
                .filter(g -> g.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public List<Exhibition> getExhibitionsByGallery(Gallery gallery) {
        // For now, return all exhibitions
        // In a more complete implementation, this would filter by gallery
        return exhibitionDao.findAll();
    }

    @Override
    public void createGallery(Gallery gallery) {
        galleryDao.save(gallery);
    }

    @Override
    public void updateGallery(Gallery gallery) {
        galleryDao.update(gallery);
    }

    @Override
    public void deleteGallery(String name) {
        galleryDao.delete(name);
    }
}
