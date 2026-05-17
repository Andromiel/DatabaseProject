package com.project.artconnect.service.impl;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.service.ArtistService;
import com.project.artconnect.persistence.JdbcArtistDao;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JDBC-based implementation of ArtistService.
 * Uses JdbcArtistDao to access the database.
 */
public class JdbcArtistService implements ArtistService {
    private final JdbcArtistDao artistDao;
    private final Map<String, Discipline> disciplines;

    public JdbcArtistService() {
        this.artistDao = new JdbcArtistDao();
        this.disciplines = new LinkedHashMap<>();
        initDisciplines();
    }

    private void initDisciplines() {
        addDiscipline("Painting");
        addDiscipline("Sculpture");
        addDiscipline("Photography");
        addDiscipline("Digital Art");
        addDiscipline("Music");
    }

    private void addDiscipline(String name) {
        disciplines.put(name, new Discipline(name));
    }

    @Override
    public List<Artist> getAllArtists() {
        return artistDao.findAll();
    }

    @Override
    public Optional<Artist> getArtistByName(String name) {
        List<Artist> artists = artistDao.findAll();
        return artists.stream()
                .filter(a -> a.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public void createArtist(Artist artist) {
        artistDao.save(artist);
    }

    @Override
    public void updateArtist(Artist artist) {
        artistDao.update(artist);
    }

    @Override
    public void deleteArtist(String name) {
        artistDao.delete(name);
    }

    @Override
    public List<Discipline> getAllDisciplines() {
        return new ArrayList<>(disciplines.values());
    }

    @Override
    public List<Artist> searchArtists(String query, String disciplineName, String city) {
        List<Artist> artists = artistDao.findAll();
        
        return artists.stream()
                .filter(a -> query == null || a.getName().toLowerCase().contains(query.toLowerCase()))
                .filter(a -> city == null || city.isEmpty() || a.getCity().equalsIgnoreCase(city))
                .collect(Collectors.toList());
    }
}
