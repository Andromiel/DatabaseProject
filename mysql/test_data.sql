-- Test Data for ArtConnect Database
-- This file contains sample data to test the application

USE ArtConnect;

-- Clear existing data (in case of re-running)
DELETE FROM belongsTo;
DELETE FROM featuredIn;
DELETE FROM booking;
DELETE FROM favouriteDisciplines;
DELETE FROM masteredDisciplines;
DELETE FROM Review;
DELETE FROM Artwork;
DELETE FROM Exhibition;
DELETE FROM Workshop;
DELETE FROM Gallery;
DELETE FROM Community;
DELETE FROM Discipline;
DELETE FROM Artist;
DELETE FROM City;
DELETE FROM User_;

-- Insert Cities
INSERT INTO City (city_id, name) VALUES 
(1, 'Florence'),
(2, 'Paris'),
(3, 'London'),
(4, 'New York'),
(5, 'San Francisco'),
(6, 'Mexico City'),
(7, 'Giverny');

-- Insert Artists
INSERT INTO Artist (artist_id, first_name, last_name, email, birth_year, city) VALUES 
(1, 'Leonardo', 'Vinci', 'leo@vincistudio.it', 1452, 'Florence'),
(2, 'Claude', 'Monet', 'claude@monet.fr', 1840, 'Giverny'),
(3, 'Ansel', 'Adams', 'ansel@adams.co', 1902, 'San Francisco'),
(4, 'Frida', 'Kahlo', 'frida@kahlo.mx', 1907, 'Mexico City'),
(5, 'Auguste', 'Rodin', 'auguste@rodin.fr', 1840, 'Paris');

-- Insert Users
INSERT INTO User_ (user_id, type_user, first_name, last_name) VALUES 
(1, 'GalleryOwner', 'John', 'Smith'),
(2, 'GalleryOwner', 'Marie', 'Dubois'),
(3, 'member', 'Alice', 'Wonderland'),
(4, 'member', 'Bob', 'Ross'),
(5, 'member', 'Charlie', 'Brown');

-- Insert Disciplines
INSERT INTO Discipline (discipline_id, name) VALUES
('painting', 'Painting'),
('photography', 'Photography'),
('sculpture', 'Sculpture'),
('digital', 'Digital Art');

-- Insert Galleries
INSERT INTO Gallery (gallery_id, name, street, rating, user_id, city_id) VALUES 
(1, 'Louvre Replica', '42 Rue de l''Art', 4.8, 1, 2),
(2, 'Modern Art Hub', '123 Gallery Lane', 4.5, 2, 3),
(3, 'San Francisco Contemporary', '999 Market Street', 4.7, 1, 5);

-- Insert Workshops
INSERT INTO Workshop (workshop_id, title, date_, price, level, artist_id) VALUES 
(1, 'Mastering Oil Painting', '2026-05-20', 150.00, 'Intermediate', 1),
(2, 'Impressionist Landscapes', '2026-05-25', 120.00, 'Beginner', 2),
(3, 'Sculpting Modernity', '2026-06-01', 200.00, 'Advanced', 5),
(4, 'Photography Essentials', '2026-06-10', 100.00, 'Beginner', 3);

-- Insert Exhibitions
INSERT INTO Exhibition (exhibition_id, title, start_date, theme, gallery_id) VALUES 
(1, 'Renaissance Masters', '2026-05-15', 'Historical', 1),
(2, 'Modern Impressionism', '2026-06-01', 'Impressionist', 1),
(3, 'Contemporary Photography', '2026-06-15', 'Photography', 2),
(4, 'Sculpture Through Ages', '2026-07-01', 'Sculpture', 3);

-- Insert Artworks
INSERT INTO Artwork (artwork_id, title, type, price, status, gallery_id, artist_id) VALUES 
(1, 'Mona Lisa', 'Painting', 99999999.99, 'EXHIBITED', 1, 1),
(2, 'Water Lilies', 'Painting', 50000.00, 'FOR_SALE', 1, 2),
(3, 'The Thinker', 'Sculpture', 75000.00, 'EXHIBITED', 3, 5),
(4, 'Monolith', 'Photography', 5000.00, 'FOR_SALE', 2, 3),
(5, 'Self Portrait', 'Painting', 35000.00, 'FOR_SALE', 1, 4),
(6, 'Starry Night Study', 'Painting', 15000.00, 'SOLD', 1, 2),
(7, 'Mountain Landscape', 'Photography', 3000.00, 'FOR_SALE', 2, 3);

-- Insert Community Members
INSERT INTO Community (community_id, user_id) VALUES 
(1, 3),
(2, 4),
(3, 5);

-- Insert belongsTo relationships (users in communities)
INSERT INTO belongsTo (user_id, community_id) VALUES 
(3, 1),
(4, 1),
(5, 2);

-- Insert featuredIn links
INSERT INTO featuredIn (artwork_id, exhibition_id) VALUES
(1, 1),
(2, 1),
(3, 2),
(4, 3);

-- Insert reviews
INSERT INTO Review (review_id, rating, comment, artwork_id, user_id) VALUES
(1, '5', 'Outstanding', 1, 3),
(2, '4', 'Great composition', 2, 4),
(3, '5', 'Love it', 3, 5);

-- Favourite disciplines
INSERT INTO favouriteDisciplines (user_id, discipline_id) VALUES
(3, 'painting'),
(4, 'photography'),
(5, 'digital');

-- Bookings
INSERT INTO booking (user_id, workshop_id, date_, payment_status) VALUES
(3, 1, '2026-05-01', 'paid'),
(4, 2, '2026-05-03', 'pending'),
(5, 3, '2026-05-04', 'paid');

-- Mastered disciplines
INSERT INTO masteredDisciplines (artist_id, discipline_id) VALUES
(1, 'painting'),
(2, 'painting'),
(3, 'photography'),
(4, 'digital'),
(5, 'sculpture');

-- Verify the data
SELECT 'Artists' as Table_Name, COUNT(*) as Count FROM Artist
UNION ALL
SELECT 'Galleries', COUNT(*) FROM Gallery
UNION ALL
SELECT 'Workshops', COUNT(*) FROM Workshop
UNION ALL
SELECT 'Exhibitions', COUNT(*) FROM Exhibition
UNION ALL
SELECT 'Artworks', COUNT(*) FROM Artwork
UNION ALL
SELECT 'Community Members', COUNT(*) FROM Community;
