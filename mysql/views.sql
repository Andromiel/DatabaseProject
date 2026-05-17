-- Views for ArtConnect using the new schema (User_, Community, belongsTo, featuredIn)

USE ArtConnect;

CREATE OR REPLACE VIEW User_Community_View AS
SELECT
    u.user_id,
    u.first_name,
    u.last_name,
    u.type_user,
    c.community_id
FROM Community c
JOIN User_ u ON c.user_id = u.user_id;

CREATE OR REPLACE VIEW Gallery_Detail_View AS
SELECT
    g.gallery_id,
    g.name AS gallery_name,
    g.street,
    g.rating,
    u.first_name AS curator_first_name,
    u.last_name AS curator_last_name,
    c.name AS city_name
FROM Gallery g
JOIN User_ u ON g.user_id = u.user_id
JOIN City c ON g.city_id = c.city_id;

CREATE OR REPLACE VIEW Artwork_Detail_View AS
SELECT
    a.artwork_id,
    a.title,
    a.type,
    a.price,
    a.status,
    ar.artist_id,
    ar.first_name AS artist_first_name,
    ar.last_name AS artist_last_name,
    g.gallery_id,
    g.name AS gallery_name
FROM Artwork a
JOIN Artist ar ON a.artist_id = ar.artist_id
JOIN Gallery g ON a.gallery_id = g.gallery_id;

CREATE OR REPLACE VIEW Available_Artwork_View AS
SELECT *
FROM Artwork_Detail_View
WHERE status = 'available';

select * from Available_Artwork_View;