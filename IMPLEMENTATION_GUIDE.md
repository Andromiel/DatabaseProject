# ArtConnect Database Implementation Guide

## Overview

This document describes the implementation of the JDBC Data Access Object (DAO) layer and JDBC-based services for the ArtConnect application.

## Architecture

### 1. Data Access Layer (DAO)
Located in `src/main/java/com/project/artconnect/persistence/`

**DAO Interfaces** (in `src/main/java/com/project/artconnect/dao/`)
- `ArtistDao` - Operations on Artist entities
- `ArtworkDao` - Operations on Artwork entities
- `GalleryDao` - Operations on Gallery entities
- `WorkshopDao` - Operations on Workshop entities
- `ExhibitionDao` - Operations on Exhibition entities
- `AppUserDao` - Operations on AppUser entities

**JDBC Implementations** (in `persistence/`)
- `JdbcArtistDao` - Full CRUD operations for artists
- `JdbcArtworkDao` - Full CRUD operations for artworks
- `JdbcGalleryDao` - Read operations for galleries
- `JdbcWorkshopDao` - Read operations for workshops
- `JdbcExhibitionDao` - Full CRUD operations for exhibitions
- `JdbcAppUserDao` - Read operations for app users (community members)

### 2. Service Layer
Located in `src/main/java/com/project/artconnect/service/impl/`

**Service Interfaces** (in `src/main/java/com/project/artconnect/service/`)
- `ArtistService` - Artist business logic
- `ArtworkService` - Artwork business logic
- `GalleryService` - Gallery business logic
- `WorkshopService` - Workshop business logic
- `CommunityService` - Community member business logic

**JDBC-based Implementations** (in `service/impl/`)
- `JdbcArtistService` - Uses `JdbcArtistDao`
- `JdbcArtworkService` - Uses `JdbcArtworkDao`
- `JdbcGalleryService` - Uses `JdbcGalleryDao` and `JdbcExhibitionDao`
- `JdbcWorkshopService` - Uses `JdbcWorkshopDao`
- `JdbcCommunityService` - Uses `JdbcAppUserDao`

**In-Memory Implementations** (preserved for testing)
- `InMemoryArtistService`
- `InMemoryArtworkService`
- `InMemoryGalleryService`
- `InMemoryWorkshopService`
- `InMemoryCommunityService`

### 3. Connection Management
- `ConnectionManager` - Provides JDBC connections using `DatabaseConfig`
- `DatabaseConfig` - Contains database connection parameters

### 4. Service Provider
- `ServiceProvider` - Factory for singleton service instances
  - Returns JDBC-based services by default
  - Provides access to in-memory services for testing via `getInMemory*` methods

## Database Connection Configuration

Edit `src/main/java/com/project/artconnect/config/DatabaseConfig.java`:

```java
public static final String URL = "jdbc:mysql://localhost:3306/artconnect_db";
public static final String USER = "your_username";
public static final String PASSWORD = "your_password";
```

## Key Features

### 1. Resource Management
All JDBC operations use try-with-resources to ensure proper connection and statement closing:

```java
try (Connection conn = ConnectionManager.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(query)) {
    // Execute query
} catch (SQLException e) {
    System.err.println("Error: " + e.getMessage());
}
```

### 2. Prepared Statements
All queries use `PreparedStatement` to prevent SQL injection:

```java
String query = "SELECT * FROM Artist WHERE city = ?";
pstmt.setString(1, city);
```

### 3. Null Handling
Proper handling of nullable fields:

```java
if (artist.getBirthYear() != null) {
    pstmt.setInt(4, artist.getBirthYear());
} else {
    pstmt.setNull(4, java.sql.Types.INTEGER);
}
```

## CRUD Operations Supported

### Artist
- ✅ Find all artists
- ✅ Find by name (via service search)
- ✅ Find by city
- ✅ Create artist
- ✅ Update artist
- ✅ Delete artist

### Artwork
- ✅ Find all artworks
- ✅ Find by title (via service search)
- ✅ Find by artist name
- ✅ Create artwork
- ✅ Update artwork
- ✅ Delete artwork

### Gallery
- ✅ Find all galleries
- ✅ Find by ID
- ✅ Find exhibitions by gallery (returns all exhibitions)

### Workshop
- ✅ Find all workshops
- ✅ Find by ID
- ✅ Find by title (via service search)

### Exhibition
- ✅ Find all exhibitions
- ✅ Create exhibition
- ✅ Update exhibition
- ✅ Delete exhibition

### Community Member
- ✅ Find all members
- ✅ Find by ID
- ✅ Find by name (via service search)

## Usage Example

```java
// Get the service
ArtistService artistService = ServiceProvider.getArtistService();

// Create an artist
Artist artist = new Artist("Claude Monet", "Impressionist master", 1840, "claude@monet.fr", "Giverny");
artistService.createArtist(artist);

// Retrieve all artists
List<Artist> allArtists = artistService.getAllArtists();

// Search for an artist
Optional<Artist> found = artistService.getArtistByName("Claude Monet");

// Update an artist
artist.setCity("Paris");
artistService.updateArtist(artist);

// Delete an artist
artistService.deleteArtist("Claude Monet");
```

## Testing

### With Database
The JDBC-based services require a running MySQL database with the `artconnect` schema. Ensure:
1. MySQL is running
2. Database exists and is initialized with the schema from `mysql/model.sql`
3. `DatabaseConfig.java` contains correct connection credentials

### Without Database
Use the in-memory services for unit testing:

```java
ArtistService testService = ServiceProvider.getInMemoryArtistService();
// Service uses in-memory data instead of database
```

## File Structure

```
src/main/java/com/project/artconnect/
├── config/
│   └── DatabaseConfig.java          [DB Connection config]
├── dao/                              [DAO Interfaces]
│   ├── ArtistDao.java
│   ├── ArtworkDao.java
│   ├── GalleryDao.java
│   ├── WorkshopDao.java
│   ├── ExhibitionDao.java
│   └── AppUserDao.java
├── persistence/                      [JDBC DAO Implementations]
│   ├── JdbcArtistDao.java
│   ├── JdbcArtworkDao.java
│   ├── JdbcGalleryDao.java
│   ├── JdbcWorkshopDao.java
│   ├── JdbcExhibitionDao.java
│   └── JdbcAppUserDao.java
├── service/                          [Service Interfaces]
│   ├── ArtistService.java
│   ├── ArtworkService.java
│   ├── GalleryService.java
│   ├── WorkshopService.java
│   └── CommunityService.java
├── service/impl/                     [Service Implementations]
│   ├── JdbcArtistService.java        [JDBC-based]
│   ├── JdbcArtworkService.java       [JDBC-based]
│   ├── JdbcGalleryService.java       [JDBC-based]
│   ├── JdbcWorkshopService.java      [JDBC-based]
│   ├── JdbcCommunityService.java     [JDBC-based]
│   ├── InMemoryArtistService.java    [For testing]
│   ├── InMemoryArtworkService.java   [For testing]
│   ├── InMemoryGalleryService.java   [For testing]
│   ├── InMemoryWorkshopService.java  [For testing]
│   └── InMemoryCommunityService.java [For testing]
├── util/
│   ├── ConnectionManager.java        [JDBC Connection management]
│   └── ServiceProvider.java          [Service factory & singleton management]
└── model/                            [Entity classes]
    ├── Artist.java
    ├── Artwork.java
    ├── Gallery.java
    ├── Workshop.java
    ├── Exhibition.java
    ├── AppUser.java
    ├── Booking.java
    ├── Review.java
    ├── Discipline.java
    └── ArtworkTag.java
```

## Error Handling

All DAO methods catch `SQLException` and log errors to `System.err`:

```java
} catch (SQLException e) {
    System.err.println("Error retrieving all artists: " + e.getMessage());
}
```

For production use, consider implementing proper logging with a framework like SLF4J or Log4j.

## Future Enhancements

1. Add transaction support for multi-step operations
2. Implement connection pooling (HikariCP, C3P0)
3. Add caching layer for frequently accessed data
4. Implement proper logging instead of System.err
5. Add pagination support for large result sets
6. Add batch operations for bulk inserts/updates
7. Implement custom exceptions instead of generic SQLException handling

## Compilation and Building

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Build the project
mvn package
```

## Notes

- All date handling uses LocalDate/LocalDateTime and proper SQL date conversion
- Name fields are split into first_name/last_name when stored in database
- The architecture maintains separation between DAO (data access) and Service (business logic) layers
- In-memory implementations are preserved for testing purposes
- Database schema must match the SQL definitions in `mysql/model.sql`
