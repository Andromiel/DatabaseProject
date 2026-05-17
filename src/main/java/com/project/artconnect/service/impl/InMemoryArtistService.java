package com.project.artconnect.service.impl;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.service.ArtistService;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryArtistService implements ArtistService {
    private final Map<String, Artist> artists = new LinkedHashMap<>();
    private final Map<String, Discipline> disciplines = new LinkedHashMap<>();

    public InMemoryArtistService() {
    }

    public void initData(ArtistService artistService) {
        artists.clear();
        disciplines.clear();

        // Disciplines
        addDiscipline("Painting");
        addDiscipline("Sculpture");
        addDiscipline("Photography");
        addDiscipline("Digital Art");
        addDiscipline("Music");

        if (artistService == null) {
            return;
        }

        for (Artist artist : artistService.getAllArtists()) {
            artists.put(artist.getName(), artist);
        }
    }

    private void addDiscipline(String name) {
        disciplines.put(name, new Discipline(name));
    }

    private void addArtist(String name, String bio, int year, String email, String city, String... disciplineNames) {
        Artist a = new Artist(name, bio, year, email, city);
        for (String dName : disciplineNames) {
            if (disciplines.containsKey(dName)) {
                a.getDisciplines().add(disciplines.get(dName));
            }
        }
        artists.put(name, a);
    }

    @Override
    public List<Artist> getAllArtists() {
        return new ArrayList<>(artists.values());
    }

    @Override
    public Optional<Artist> getArtistByName(String name) {
        return Optional.ofNullable(artists.get(name));
    }

    @Override
    public void createArtist(Artist artist) {
        artists.put(artist.getName(), artist);
    }

    @Override
    public void updateArtist(Artist artist) {
        artists.put(artist.getName(), artist);
    }

    @Override
    public void deleteArtist(String name) {
        artists.remove(name);
    }

    @Override
    public List<Discipline> getAllDisciplines() {
        return new ArrayList<>(disciplines.values());
    }

    @Override
    public List<Artist> searchArtists(String query, String disciplineName, String city) {
        return artists.values().stream()
                .filter(a -> query == null || a.getName().toLowerCase().contains(query.toLowerCase()))
                .filter(a -> city == null || city.isEmpty() || a.getCity().equalsIgnoreCase(city))
                .filter(a -> disciplineName == null
                        || a.getDisciplines().stream().anyMatch(d -> d.getName().equals(disciplineName)))
                .collect(Collectors.toList());
    }
}
