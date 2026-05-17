DROP DATABASE IF EXISTS ArtConnect;
CREATE DATABASE ArtConnect;
USE ArtConnect;

CREATE TABLE User_(
   user_id INT,
   type_user VARCHAR(50),
   last_name VARCHAR(50),
   first_name VARCHAR(50),
   PRIMARY KEY(user_id)
);

CREATE TABLE Artist(
   artist_id INT,
   city VARCHAR(50),
   email VARCHAR(50),
   birth_year INT,
   first_name VARCHAR(50),
   last_name VARCHAR(50),
   PRIMARY KEY(artist_id)
);

CREATE TABLE Workshop(
   workshop_id INT,
   title VARCHAR(50),
   date_ DATE,
   price DECIMAL(15,2),
   level VARCHAR(50),
   artist_id INT NOT NULL,
   PRIMARY KEY(workshop_id),
   FOREIGN KEY(artist_id) REFERENCES Artist(artist_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Community(
   community_id INT,
   user_id INT NOT NULL,
   PRIMARY KEY(community_id),
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE City(
   city_id INT,
   name VARCHAR(50),
   PRIMARY KEY(city_id)
);

CREATE TABLE Discipline(
   discipline_id VARCHAR(50),
   name VARCHAR(50),
   PRIMARY KEY(discipline_id)
);

CREATE TABLE Gallery(
   gallery_id INT,
   name VARCHAR(50),
   street VARCHAR(50),
   rating DECIMAL(15,2),
   user_id INT NOT NULL,
   city_id INT NOT NULL,
   PRIMARY KEY(gallery_id),
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(city_id) REFERENCES City(city_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Exhibition(
   exhibition_id INT,
   title VARCHAR(50),
   start_date DATE,
   theme VARCHAR(50),
   gallery_id INT NOT NULL,
   PRIMARY KEY(exhibition_id),
   FOREIGN KEY(gallery_id) REFERENCES Gallery(gallery_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Artwork(
   artwork_id INT,
   title VARCHAR(50),
   type VARCHAR(50),
   price DECIMAL(15,2),
   status VARCHAR(50),
   gallery_id INT NOT NULL,
   artist_id INT NOT NULL,
   PRIMARY KEY(artwork_id),
   FOREIGN KEY(gallery_id) REFERENCES Gallery(gallery_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(artist_id) REFERENCES Artist(artist_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE Review(
   review_id INT,
   rating VARCHAR(50),
   comment VARCHAR(255),
   artwork_id INT NOT NULL,
   user_id INT NOT NULL,
   PRIMARY KEY(review_id),
   FOREIGN KEY(artwork_id) REFERENCES Artwork(artwork_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE belongsTo(
   user_id INT,
   community_id INT,
   PRIMARY KEY(user_id, community_id),
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(community_id) REFERENCES Community(community_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE featuredIn(
   artwork_id INT,
   exhibition_id INT,
   PRIMARY KEY(artwork_id, exhibition_id),
   FOREIGN KEY(artwork_id) REFERENCES Artwork(artwork_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(exhibition_id) REFERENCES Exhibition(exhibition_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE favouriteDisciplines(
   user_id INT,
   discipline_id VARCHAR(50),
   PRIMARY KEY(user_id, discipline_id),
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(discipline_id) REFERENCES Discipline(discipline_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE booking(
   user_id INT,
   workshop_id INT,
   date_ DATE,
   payment_status VARCHAR(50),
   PRIMARY KEY(user_id, workshop_id),
   FOREIGN KEY(user_id) REFERENCES User_(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(workshop_id) REFERENCES Workshop(workshop_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE masteredDisciplines(
   artist_id INT,
   discipline_id VARCHAR(50),
   PRIMARY KEY(artist_id, discipline_id),
   FOREIGN KEY(artist_id) REFERENCES Artist(artist_id) ON DELETE CASCADE ON UPDATE CASCADE,
   FOREIGN KEY(discipline_id) REFERENCES Discipline(discipline_id) ON DELETE CASCADE ON UPDATE CASCADE
);

