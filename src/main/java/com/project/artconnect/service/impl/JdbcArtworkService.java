package com.project.artconnect.service.impl;

import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Artist;
import com.project.artconnect.service.ArtworkService;
import com.project.artconnect.persistence.JdbcArtworkDao;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-based implementation of ArtworkService.
 * Uses JdbcArtworkDao to access the database.
 */
public class JdbcArtworkService implements ArtworkService {
    private final JdbcArtworkDao artworkDao;

    public JdbcArtworkService() {
        this.artworkDao = new JdbcArtworkDao();
    }

    @Override
    public List<Artwork> getAllArtworks() {
        return artworkDao.findAll();
    }

    @Override
    public Optional<Artwork> getArtworkByTitle(String title) {
        List<Artwork> artworks = artworkDao.findAll();
        return artworks.stream()
                .filter(a -> a.getTitle().equalsIgnoreCase(title))
                .findFirst();
    }

    @Override
    public List<Artwork> getArtworksByArtist(Artist artist) {
        if (artist == null || artist.getName() == null) {
            return List.of();
        }
        return artworkDao.findByArtistName(artist.getName());
    }

    @Override
    public void createArtwork(Artwork artwork) {
        artworkDao.save(artwork);
    }

    @Override
    public void updateArtwork(Artwork artwork) {
        artworkDao.update(artwork);
    }

    @Override
    public void deleteArtwork(String title) {
        artworkDao.delete(title);
    }
}
