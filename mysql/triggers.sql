CREATE TRIGGER IF NOT EXISTS before_insert_artist
BEFORE INSERT ON Artist
FOR EACH ROW
BEGIN
   DECLARE userType VARCHAR(50);

   SELECT type_user INTO userType
   FROM User_
   WHERE user_id = NEW.artist_id;

   IF userType != 'artist' THEN
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'User must be of type artist';
   END IF;
END;

drop trigger if exists before_insert_artist;


CREATE TRIGGER IF NOT EXISTS after_insert_featuredIn
AFTER INSERT ON featuredIn
FOR EACH ROW
BEGIN
   UPDATE Artwork
   SET status = 'exhibited'
   WHERE artwork_id = NEW.artwork_id;
END;


CREATE TRIGGER IF NOT EXISTS before_insert_workshop
BEFORE INSERT ON Workshop
FOR EACH ROW
BEGIN
   IF NEW.date_ < CURDATE() THEN
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Workshop date must be in the future';
   END IF;
END;


CREATE TRIGGER IF NOT EXISTS before_insert_gallery
BEFORE INSERT ON Gallery
FOR EACH ROW
BEGIN
   IF NEW.rating < 0 OR NEW.rating > 5 THEN
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Rating must be between 0 and 5';
   END IF;
END;


CREATE TRIGGER IF NOT EXISTS before_insert_artwork
BEFORE INSERT ON Artwork
FOR EACH ROW
BEGIN
   IF NEW.status IS NULL THEN
      SET NEW.status = 'available';
   END IF;
END;


CREATE TRIGGER IF NOT EXISTS before_delete_artist
BEFORE DELETE ON Artist
FOR EACH ROW
BEGIN
   DECLARE artCount INT;

   SELECT COUNT(*) INTO artCount
   FROM Artwork
   WHERE artist_id = OLD.artist_id;

   IF artCount > 0 THEN
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Cannot delete artist with artworks';
   END IF;
END;


CREATE TRIGGER IF NOT EXISTS before_insert_belongsTo
BEFORE INSERT ON belongsTo
FOR EACH ROW
BEGIN
   DECLARE countComm INT;

   SELECT COUNT(*) INTO countComm
   FROM belongsTo
   WHERE user_id = NEW.user_id;

   IF countComm >= 5 THEN
      SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'User cannot join more than 5 communities';
   END IF;
END;