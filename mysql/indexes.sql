CREATE INDEX idx_artwork_artist_type
ON Artwork(artist_id, type);

CREATE INDEX idx_artwork_type
ON Artwork(type);

CREATE INDEX idx_workshop_date
ON Workshop(date_);

CREATE INDEX idx_workshop_artist
ON Workshop(artist_id);

CREATE INDEX idx_workshop_price
ON Workshop(price);

CREATE INDEX idx_workshop_level
ON Workshop(level);

CREATE INDEX idx_exhibition_start_date
ON Exhibition(start_date);
CREATE INDEX idx_gallery_rating
ON Gallery(rating);