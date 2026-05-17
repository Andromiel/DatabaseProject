package com.project.artconnect.service.impl;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.service.ArtistService;
import com.project.artconnect.service.ArtworkService;
import java.util.*;

public class InMemoryArtworkService implements ArtworkService {
    private final Map<String, Artwork> artworks = new LinkedHashMap<>();

    public InMemoryArtworkService() {
    }

    public void initData(ArtworkService artworkService, ArtistService artistService) {
        artworks.clear();

        if (artworkService == null) {
            return;
        }

        for (Artwork artwork : artworkService.getAllArtworks()) {
            Artist sourceArtist = artwork.getArtist();
            if (sourceArtist != null && artistService != null) {
                Artist linkedArtist = artistService.getArtistByName(sourceArtist.getName()).orElse(sourceArtist);
                artwork.setArtist(linkedArtist);
                if (!linkedArtist.getArtworks().contains(artwork)) {
                    linkedArtist.getArtworks().add(artwork);
                }
            }
            artworks.put(artwork.getTitle(), artwork);
        }
    }

    @Override
    public List<Artwork> getAllArtworks() {
        return new ArrayList<>(artworks.values());
    }

    @Override
    public Optional<Artwork> getArtworkByTitle(String title) {
        return Optional.ofNullable(artworks.get(title));
    }

    @Override
    public List<Artwork> getArtworksByArtist(Artist artist) {
        if (artist == null)
            return Collections.emptyList();
        return artist.getArtworks();
    }

    @Override
    public void createArtwork(Artwork artwork) {
        artworks.put(artwork.getTitle(), artwork);
    }

    @Override
    public void updateArtwork(Artwork artwork) {
        artworks.put(artwork.getTitle(), artwork);
    }

    @Override
    public void deleteArtwork(String title) {
        artworks.remove(title);
    }
}
