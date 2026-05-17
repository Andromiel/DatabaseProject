# ArtConnect Database Setup Instructions

## Prerequisites

- MySQL Server (version 5.7 or later)
- Java 17 or later
- Maven 3.6 or later
- The project source code

## Step 1: Database Setup

### 1.1 Start MySQL
```bash
# On macOS with Homebrew
brew services start mysql

# On Linux
sudo systemctl start mysql

# On Windows
# Use MySQL Workbench or MySQL command line
```

### 1.2 Create the Database and Schema
```bash
# Navigate to the project directory
cd "/Users/arthur.s/Scolarité efrei/I1/Bases de données 2/Projet"

# Execute the model SQL script
mysql -u root -p < mysql/model.sql
```

When prompted for password, enter your MySQL root password (or leave blank if no password is set).

### 1.3 (Optional) Load Test Data
```bash
# Load sample data for testing
mysql -u root -p < mysql/test_data.sql
```

This will insert sample artists, galleries, workshops, and exhibitions that you can use to test the application.

## Step 2: Configure Database Connection

Edit `src/main/java/com/project/artconnect/config/DatabaseConfig.java`:

```java
public class DatabaseConfig {
    public static final String URL = "jdbc:mysql://localhost:3306/ArtConnect";
    public static final String USER = "root";  // Change to your MySQL username
    public static final String PASSWORD = "password"; // Change to your MySQL password
}
```

**Common MySQL Users:**
- Default: `root` (usually empty password on first install)
- Alternative: Create a dedicated user with appropriate permissions

### Create a Dedicated MySQL User (Recommended)

```sql
-- Connect as root
mysql -u root -p

-- Create a new user
CREATE USER 'artconnect'@'localhost' IDENTIFIED BY 'your_password';

-- Grant permissions
GRANT ALL PRIVILEGES ON ArtConnect.* TO 'artconnect'@'localhost';
FLUSH PRIVILEGES;
```

Then update DatabaseConfig.java:
```java
public static final String USER = "artconnect";
public static final String PASSWORD = "your_password";
```

## Step 3: Build the Project

```bash
# Navigate to project directory
cd "/Users/arthur.s/Scolarité efrei/I1/Bases de données 2/Projet"

# Clean and compile
mvn clean compile

# Run tests
mvn test
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
```

## Step 4: Run the Application

### Option 1: From Maven
```bash
mvn clean javafx:run
```

### Option 2: From IDE
- Open the project in VS Code or your preferred IDE
- Run `MainApp.java` as a Java application

## Troubleshooting

### Connection Issues

**Error: "Communications link failure"**
- Ensure MySQL is running: `mysql -u root -p -e "SELECT 1"`
- Check DatabaseConfig.java URL is correct
- Check username and password in DatabaseConfig.java

**Error: "Unknown database 'ArtConnect'"**
```bash
# Re-create the database
mysql -u root -p < mysql/model.sql
```

**Error: "Access denied for user 'root'"**
- You entered the wrong password
- Try connecting with MySQL client first: `mysql -u root -p`
- Update the password in DatabaseConfig.java

### Compilation Issues

**Error: "Symbol cannot be resolved"**
- Ensure all dependencies are installed: `mvn clean install`
- Rebuild: `mvn clean compile`

**Error: "Cannot find MySQL driver"**
- Maven dependency should auto-download
- Force download: `mvn dependency:resolve`

### Runtime Issues

**Error: "No suitable driver found for jdbc:mysql"**
- MySQL JDBC driver is not in classpath
- Ensure pom.xml has the mysql-connector-j dependency (it should)
- Rebuild: `mvn clean install`

## Verification

### Check Database Connection
```bash
# In MySQL command line
USE ArtConnect;
SELECT COUNT(*) FROM Artist;
```

Should return the number of artists in the database.

### Check JDBC Connection Programmatically

Create a test class `TestConnection.java`:

```java
import com.project.artconnect.util.ConnectionManager;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        try {
            Connection conn = ConnectionManager.getConnection();
            System.out.println("✓ Database connection successful!");
            conn.close();
        } catch (Exception e) {
            System.err.println("✗ Connection failed: " + e.getMessage());
        }
    }
}
```

Run it:
```bash
mvn exec:java -Dexec.mainClass="TestConnection"
```

## Development Workflow

### 1. Adding New Data
```java
ArtistService artistService = ServiceProvider.getArtistService();
Artist newArtist = new Artist("Pablo Picasso", "Cubist pioneer", 1881, "pablo@picasso.es", "Barcelona");
artistService.createArtist(newArtist);
```

### 2. Querying Data
```java
ArtistService artistService = ServiceProvider.getArtistService();
List<Artist> allArtists = artistService.getAllArtists();
List<Artist> parisArtists = artistService.searchArtists(null, null, "Paris");
```

### 3. Updating Data
```java
Optional<Artist> artist = artistService.getArtistByName("Pablo Picasso");
if (artist.isPresent()) {
    Artist picasso = artist.get();
    picasso.setCity("Madrid");
    artistService.updateArtist(picasso);
}
```

### 4. Deleting Data
```java
artistService.deleteArtist("Pablo Picasso");
```

## Using In-Memory Services for Testing

If you don't have a database set up yet, you can use in-memory services:

```java
// Instead of
ArtistService service = ServiceProvider.getArtistService();

// Use
ArtistService service = ServiceProvider.getInMemoryArtistService();
```

This will use sample data stored in memory and won't require a database connection.

## Performance Considerations

### For Large Datasets
- Add indexes to frequently queried columns
- Consider implementing pagination (LIMIT/OFFSET)
- Use connection pooling (currently using basic JDBC connections)

Suggested indexes:
```sql
CREATE INDEX idx_artist_city ON Artist(city);
CREATE INDEX idx_artwork_artist ON Artwork(artist_id);
CREATE INDEX idx_exhibition_gallery ON Exhibition(gallery_id);
CREATE INDEX idx_workshop_artist ON Workshop(artist_id);
```

## Security Notes

1. **Never commit credentials** to version control
2. Create a `.env` file for sensitive data (in production)
3. Use parameterized queries (already implemented)
4. Validate all user input
5. Implement proper exception handling in production

## Next Steps

1. Run the application: `mvn clean javafx:run`
2. Test CRUD operations through the UI
3. Monitor console output for any SQL errors
4. Refer to IMPLEMENTATION_GUIDE.md for architecture details

## Support

For issues:
1. Check console output for error messages
2. Review DatabaseConfig.java settings
3. Verify MySQL is running and accessible
4. Check database schema with: `SHOW TABLES IN ArtConnect;`
