package com.project.artconnect.util;

import com.project.artconnect.service.*;
import com.project.artconnect.service.impl.*;

/**
 * Service Provider to manage singleton instances of services and handle their
 * initialization. This provider uses JDBC-based services connected to the database.
 */
public class ServiceProvider {
    private static final ArtistService artistService = new JdbcArtistService();
    private static final ArtworkService artworkService = new JdbcArtworkService();
    private static final ExhibitionService exhibitionService = new JdbcExhibitionService();
    private static final GalleryService galleryService = new JdbcGalleryService();
    private static final WorkshopService workshopService = new JdbcWorkshopService();
    private static final CommunityService communityService = new JdbcCommunityService();

    // Keep in-memory services for testing purposes
    private static final InMemoryArtistService inMemoryArtistService = new InMemoryArtistService();
    private static final InMemoryArtworkService inMemoryArtworkService = new InMemoryArtworkService();
    private static final InMemoryGalleryService inMemoryGalleryService = new InMemoryGalleryService();
    private static final InMemoryWorkshopService inMemoryWorkshopService = new InMemoryWorkshopService();
    private static final InMemoryCommunityService inMemoryCommunityService = new InMemoryCommunityService();

    static {
        // Initialize in-memory services with their dependencies (for testing)
        inMemoryArtistService.initData(artistService);
        inMemoryArtworkService.initData(artworkService, inMemoryArtistService);
        inMemoryGalleryService.initData(galleryService, exhibitionService);
        inMemoryWorkshopService.initData(workshopService, inMemoryArtistService);
        inMemoryCommunityService.initData(communityService, artworkService);
    }

    public static ArtistService getArtistService() {
        return artistService;
    }

    public static ArtworkService getArtworkService() {
        return artworkService;
    }

    public static ExhibitionService getExhibitionService() {
        return exhibitionService;
    }

    public static GalleryService getGalleryService() {
        return galleryService;
    }

    public static WorkshopService getWorkshopService() {
        return workshopService;
    }

    public static CommunityService getCommunityService() {
        return communityService;
    }

    /**
     * Returns in-memory service implementations for testing purposes.
     */
    public static InMemoryArtistService getInMemoryArtistService() {
        return inMemoryArtistService;
    }

    public static InMemoryArtworkService getInMemoryArtworkService() {
        return inMemoryArtworkService;
    }

    public static InMemoryGalleryService getInMemoryGalleryService() {
        return inMemoryGalleryService;
    }

    public static InMemoryWorkshopService getInMemoryWorkshopService() {
        return inMemoryWorkshopService;
    }

    public static InMemoryCommunityService getInMemoryCommunityService() {
        return inMemoryCommunityService;
    }
}
