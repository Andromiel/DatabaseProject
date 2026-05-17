package com.project.artconnect.service.impl;

import com.project.artconnect.model.Gallery;
import com.project.artconnect.model.Exhibition;
import com.project.artconnect.service.GalleryService;
import com.project.artconnect.service.ExhibitionService;
import java.util.*;

public class InMemoryGalleryService implements GalleryService {
    private final Map<String, Gallery> galleries = new LinkedHashMap<>();

    public InMemoryGalleryService() {
    }

    public void initData(GalleryService galleryService, ExhibitionService exhibitionService) {
        galleries.clear();

        if (galleryService == null) {
            return;
        }

        for (Gallery gallery : galleryService.getAllGalleries()) {
            gallery.getExhibitions().clear();
            galleries.put(gallery.getName(), gallery);
        }

        if (exhibitionService == null) {
            return;
        }

        for (Exhibition exhibition : exhibitionService.getAllExhibitions()) {
            Gallery exhibitionGallery = exhibition.getGallery();
            if (exhibitionGallery == null || exhibitionGallery.getName() == null) {
                continue;
            }

            Gallery targetGallery = galleries.get(exhibitionGallery.getName());
            if (targetGallery != null) {
                targetGallery.addExhibition(exhibition);
            }
        }
    }

    @Override
    public List<Gallery> getAllGalleries() {
        return new ArrayList<>(galleries.values());
    }

    @Override
    public Optional<Gallery> getGalleryByName(String name) {
        return Optional.ofNullable(galleries.get(name));
    }

    @Override
    public List<Exhibition> getExhibitionsByGallery(Gallery gallery) {
        if (gallery == null)
            return Collections.emptyList();
        return gallery.getExhibitions();
    }

    @Override
    public void deleteGallery(String name) {
        if (name != null) {
            galleries.remove(name);
        }
    }
}
