CREATE PROCEDURE CreateArtist(
   IN p_artist_id INT,
   IN p_first_name VARCHAR(50),
   IN p_last_name VARCHAR(50),
   IN p_email VARCHAR(50),
   IN p_city VARCHAR(50),
   IN p_birth_year INT
)
BEGIN

   INSERT INTO Artist(artist_id, city, email, birth_year, first_name, last_name)
   VALUES(p_artist_id, p_city, p_email, p_birth_year, p_first_name, p_last_name);
END;

CREATE PROCEDURE AddArtwork(
   IN p_artwork_id INT,
   IN p_title VARCHAR(50),
   IN p_type VARCHAR(50),
   IN p_price DECIMAL(15,2),
   IN p_gallery_id INT,
   IN p_artist_id INT
)
BEGIN
   INSERT INTO Artwork(artwork_id, title, type, price, status, gallery_id, artist_id)
   VALUES(p_artwork_id, p_title, p_type, p_price, 'available', p_gallery_id, p_artist_id);
END;

CREATE PROCEDURE SellArtwork(
   IN p_artwork_id INT
)
BEGIN
   UPDATE Artwork
   SET status = 'sold'
   WHERE artwork_id = p_artwork_id;
END;

CREATE PROCEDURE JoinCommunity(
   IN p_user_id INT,
   IN p_community_id INT
)
BEGIN
   INSERT INTO belongsTo(user_id, community_id)
   VALUES(p_user_id, p_community_id);
END;

CREATE PROCEDURE AddUserFavouriteDiscipline(
   IN p_user_id INT,
   IN p_discipline_id VARCHAR(50)
)
BEGIN
   INSERT INTO favouriteDisciplines(user_id, discipline_id)
   VALUES(p_user_id, p_discipline_id);
END;

CREATE PROCEDURE AddFeaturedArtwork(
   IN p_artwork_id INT,
   IN p_exhibition_id INT
)
BEGIN
   INSERT INTO featuredIn(artwork_id, exhibition_id)
   VALUES(p_artwork_id, p_exhibition_id);
END;


CREATE PROCEDURE CreateWorkshop(
   IN p_id INT,
   IN p_title VARCHAR(50),
   IN p_date DATE,
   IN p_price DECIMAL(15,2),
   IN p_level VARCHAR(50),
   IN p_artist_id INT
)
BEGIN
   INSERT INTO Workshop
   VALUES(p_id, p_title, p_date, p_price, p_level, p_artist_id);
END;


CREATE PROCEDURE CreateExhibition(
   IN p_id INT,
   IN p_title VARCHAR(50),
   IN p_start_date DATE,
   IN p_theme VARCHAR(50),
   IN p_gallery_id INT
)
BEGIN
   INSERT INTO Exhibition
   VALUES(p_id, p_title, p_start_date, p_theme, p_gallery_id);
END;

CREATE PROCEDURE GetArtistsByArtworkType(IN p_type VARCHAR(50))
BEGIN
   SELECT DISTINCT a.artist_id, a.first_name, a.last_name
   FROM Artist a
   JOIN Artwork aw ON a.artist_id = aw.artist_id
   WHERE aw.type = p_type;
END;

CREATE PROCEDURE GetFeaturedExhibitions()
BEGIN
   SELECT e.exhibition_id, e.title, e.start_date, e.theme,
          g.name AS gallery_name, g.rating
   FROM Exhibition e
   JOIN Gallery g ON e.gallery_id = g.gallery_id
   WHERE g.rating >= 4
   ORDER BY g.rating DESC, e.start_date DESC;
END;

CREATE PROCEDURE GetUpcomingExhibitions()
BEGIN
   SELECT e.exhibition_id, e.title, e.start_date, e.theme,
          g.name AS gallery_name
   FROM Exhibition e
   JOIN Gallery g ON e.gallery_id = g.gallery_id
   WHERE e.start_date > CURDATE()
   ORDER BY e.start_date ASC;
END;

CREATE PROCEDURE GetFeaturedWorkshops()
BEGIN
   SELECT w.workshop_id, w.title, w.date_, w.price, w.level,
          a.first_name, a.last_name
   FROM Workshop w
   JOIN Artist a ON w.artist_id = a.artist_id
   WHERE w.price > 100 OR w.level = 'advanced'
   ORDER BY w.price DESC, w.date_ DESC;
END;

CREATE PROCEDURE GetUpcomingWorkshops()
BEGIN
   SELECT w.workshop_id, w.title, w.date_, w.price, w.level,
          a.first_name, a.last_name
   FROM Workshop w
   JOIN Artist a ON w.artist_id = a.artist_id
   WHERE w.date_ > CURDATE()
   ORDER BY w.date_ ASC;
END;

CREATE PROCEDURE SellArtworkTransaction(IN p_artwork_id INT)
BEGIN
   DECLARE v_status VARCHAR(50);

   START TRANSACTION;

   -- Lock row to avoid race conditions
   SELECT status INTO v_status
   FROM Artwork
   WHERE artwork_id = p_artwork_id
   FOR UPDATE;

   IF v_status != 'available' THEN
      ROLLBACK;
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Artwork is not available';
   END IF;

   UPDATE Artwork
   SET status = 'sold',
       gallery_id = NULL
   WHERE artwork_id = p_artwork_id;

   COMMIT;
END;