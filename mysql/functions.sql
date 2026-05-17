CREATE FUNCTION GetArtistAge(p_artist_id INT)
RETURNS INT
DETERMINISTIC
BEGIN
   DECLARE age INT;

   SELECT YEAR(CURDATE()) - birth_year
   INTO age
   FROM Artist
   WHERE artist_id = p_artist_id;

   RETURN age;
END;


CREATE FUNCTION TotalArtistValue(p_artist_id INT)
RETURNS DECIMAL(15,2)
DETERMINISTIC
BEGIN
   DECLARE total DECIMAL(15,2);

   SELECT SUM(price)
   INTO total
   FROM Artwork
   WHERE artist_id = p_artist_id;

   RETURN IFNULL(total, 0);
END;

CREATE FUNCTION CountGalleryArtworks(p_gallery_id INT)
RETURNS INT
DETERMINISTIC
BEGIN
   DECLARE total INT;

   SELECT COUNT(*)
   INTO total
   FROM Artwork
   WHERE gallery_id = p_gallery_id;

   RETURN total;
END;


CREATE FUNCTION IsArtworkAvailable(p_artwork_id INT)
RETURNS BOOLEAN
DETERMINISTIC
BEGIN
   DECLARE result BOOLEAN;

   SELECT status = 'available'
   INTO result
   FROM Artwork
   WHERE artwork_id = p_artwork_id;

   RETURN result;
END;

CREATE FUNCTION MostFrequentArtworkType(p_artist_id INT)
RETURNS VARCHAR(50)
DETERMINISTIC
BEGIN
   DECLARE result VARCHAR(50);

   SELECT type
   INTO result
   FROM Artwork
   WHERE artist_id = p_artist_id
   GROUP BY type
   ORDER BY COUNT(*) DESC
   LIMIT 1;

   RETURN result;
END;

CREATE FUNCTION CountUserCommunities(p_user_id INT)
RETURNS INT
DETERMINISTIC
BEGIN
   DECLARE total INT;

   SELECT COUNT(*)
   INTO total
   FROM belongsTo
   WHERE user_id = p_user_id;

   RETURN total;
END;

CREATE FUNCTION CountFeaturedArtworks(p_exhibition_id INT)
RETURNS INT
DETERMINISTIC
BEGIN
   DECLARE total INT;

   SELECT COUNT(*)
   INTO total
   FROM featuredIn
   WHERE exhibition_id = p_exhibition_id;

   RETURN total;
END;

