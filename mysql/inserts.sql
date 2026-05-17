-- Users
INSERT INTO User_ (user_id, type_user, last_name, first_name) VALUES
(1, 'collector', 'Martin', 'Sophie'),
(2, 'enthusiast', 'Dubois', 'Pierre'),
(3, 'gallery_owner', 'Leroy', 'Claire'),
(4, 'collector', 'Bernard', 'Lucas'),
(5, 'enthusiast', 'Petit', 'Emma'),
(6, 'gallery_owner', 'Moreau', 'Jean'),
(7, 'collector', 'Simon', 'Alice');

-- Artist
INSERT INTO Artist (artist_id, city, email, birth_year, first_name, last_name) VALUES
(1, 'Paris', 'camille.rousseau@mail.com', 1985, 'Camille', 'Rousseau'),
(2, 'Lyon', 'marc.fontaine@mail.com', 1979, 'Marc', 'Fontaine'),
(3, 'Bordeaux', 'lea.garnier@mail.com', 1992, 'Léa', 'Garnier'),
(4, 'Marseille', 'hugo.blanc@mail.com', 1988, 'Hugo', 'Blanc'),
(5, 'Nantes', 'ines.chevalier@mail.com', 1995, 'Inès', 'Chevalier'),
(6, 'Toulouse', 'theo.lambert@mail.com', 1982, 'Théo', 'Lambert');

-- Workshop
INSERT INTO Workshop (workshop_id, title, date_, price, level, artist_id) VALUES
(1, 'Watercolor Basics', '2025-03-10', 45.00, 'beginner', 1),
(2, 'Portrait in Oil', '2025-04-05', 90.00, 'intermediate', 2),
(3, 'Abstract Sculpture', '2025-05-15', 75.00, 'advanced', 3),
(4, 'Ink & Calligraphy', '2025-06-01', 50.00, 'beginner', 4),
(5, 'Digital Illustration', '2025-07-20', 60.00, 'intermediate', 5),
(6, 'Life Drawing', '2025-08-12', 55.00, 'advanced', 6);

-- Community
INSERT INTO Community (community_id, user_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6);

-- Discipline
INSERT INTO Discipline (discipline_id, name) VALUES
('painting', 'Painting'),
('photography', 'Photography'),
('sculpture', 'Sculpture'),
('digital', 'Digital Art'),
('drawing', 'Drawing');

-- City
INSERT INTO City (city_id, name) VALUES
(1, 'Paris'),
(2, 'Lyon'),
(3, 'Bordeaux'),
(4, 'Marseille'),
(5, 'Nantes'),
(6, 'Toulouse');

-- Gallery
INSERT INTO Gallery (gallery_id, name, street, rating, user_id, city_id) VALUES
(1, 'Galerie Lumière', '12 Rue de Rivoli', 4.80, 3, 1),
(2, 'Art & Co', '45 Avenue Foch', 4.50, 6, 2),
(3, 'Espace Créatif', '8 Rue Sainte-Catherine', 4.20, 3, 3),
(4, 'Le Cadre Blanc', '22 Boulevard Longchamp', 4.70, 6, 4),
(5, 'Galerie Horizon', '5 Rue Crébillon', 4.30, 3, 5),
(6, 'Atelier Sud', '17 Rue Alsace-Lorraine', 4.60, 6, 6);

-- Exhibition
INSERT INTO Exhibition (exhibition_id, title, start_date, theme, gallery_id) VALUES
(1, 'Colors of Spring', '2025-03-01', 'Nature', 1),
(2, 'Urban Visions', '2025-04-15', 'City Life', 2),
(3, 'Abstract Worlds', '2025-05-10', 'Abstract', 3),
(4, 'Human Forms', '2025-06-20', 'Figurative', 4),
(5, 'Light & Shadow', '2025-07-05', 'Photography', 5),
(6, 'New Voices', '2025-08-01', 'Contemporary', 6);

-- Artwork
INSERT INTO Artwork (artwork_id, title, type, price, status, gallery_id, artist_id) VALUES
(1, 'Morning Mist', 'painting', 1200.00, 'available', 1, 1),
(2, 'City at Dusk', 'photography', 450.00, 'sold', 2, 2),
(3, 'Fluid Motion', 'sculpture', 3200.00, 'available', 3, 3),
(4, 'Silent Portrait', 'painting', 870.00, 'reserved', 4, 4),
(5, 'Echo', 'digital', 600.00, 'available', 5, 5),
(6, 'Broken Lines', 'drawing', 340.00, 'sold', 6, 6);

-- Review
INSERT INTO Review (review_id, rating, comment, artwork_id, user_id) VALUES
(1, '5', 'Amazing work', 1, 1),
(2, '4', 'Beautiful colors', 2, 2),
(3, '5', 'Very inspiring', 3, 4);

-- belongsTo
INSERT INTO belongsTo (user_id, community_id) VALUES
(1, 1),
(2, 1),
(3, 2),
(4, 2),
(5, 3),
(6, 3),
(7, 1);

-- featuredIn
INSERT INTO featuredIn (artwork_id, exhibition_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6);

-- favouriteDisciplines
INSERT INTO favouriteDisciplines (user_id, discipline_id) VALUES
(1, 'painting'),
(2, 'photography'),
(3, 'sculpture'),
(4, 'digital'),
(5, 'drawing');

-- booking
INSERT INTO booking (user_id, workshop_id, date_, payment_status) VALUES
(1, 1, '2025-02-15', 'paid'),
(2, 2, '2025-03-12', 'pending'),
(3, 3, '2025-04-20', 'paid');

-- masteredDisciplines
INSERT INTO masteredDisciplines (artist_id, discipline_id) VALUES
(1, 'painting'),
(2, 'painting'),
(3, 'sculpture'),
(4, 'painting'),
(5, 'digital'),
(6, 'drawing');