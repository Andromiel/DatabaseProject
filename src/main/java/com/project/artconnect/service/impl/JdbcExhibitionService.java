package com.project.artconnect.service.impl;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.service.ExhibitionService;
import com.project.artconnect.persistence.JdbcExhibitionDao;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of ExhibitionService.
 * Uses JdbcExhibitionDao to access the database.
 */
public class JdbcExhibitionService implements ExhibitionService {
    private final JdbcExhibitionDao exhibitionDao;

    public JdbcExhibitionService() {
        this.exhibitionDao = new JdbcExhibitionDao();
    }

    @Override
    public List<Exhibition> getAllExhibitions() {
        return exhibitionDao.findAll();
    }

    @Override
    public Optional<Exhibition> getExhibitionByTitle(String title) {
        List<Exhibition> exhibitions = exhibitionDao.findAll();
        return exhibitions.stream()
                .filter(e -> e.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }

    @Override
    public void createExhibition(Exhibition exhibition) {
        exhibitionDao.save(exhibition);
    }

    @Override
    public void updateExhibition(Exhibition exhibition) {
        exhibitionDao.update(exhibition);
    }

    @Override
    public void deleteExhibition(String title) {
        exhibitionDao.delete(title);
    }
}
