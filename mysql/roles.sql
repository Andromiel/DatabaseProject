-- Drop and create roles
DROP ROLE IF EXISTS app_admin;
CREATE ROLE app_admin;
DROP ROLE IF EXISTS artist_role;
CREATE ROLE artist_role;
DROP ROLE IF EXISTS gallery_owner_role;
CREATE ROLE gallery_owner_role;
DROP ROLE IF EXISTS member_role;
CREATE ROLE member_role;

-- Create role-based user accounts
DROP USER IF EXISTS 'app_admin'@'localhost';
CREATE USER 'app_admin'@'localhost' IDENTIFIED BY 'admin_password';

DROP USER IF EXISTS 'artist_user'@'localhost';
CREATE USER 'artist_user'@'localhost' IDENTIFIED BY 'artist_password';

DROP USER IF EXISTS 'gallery_owner_user'@'localhost';
CREATE USER 'gallery_owner_user'@'localhost' IDENTIFIED BY 'gallery_owner_password';

DROP USER IF EXISTS 'member_user'@'localhost';
CREATE USER 'member_user'@'localhost' IDENTIFIED BY 'member_password';

-- Grant roles to users and set as default
GRANT app_admin TO 'app_admin'@'localhost';
ALTER USER 'app_admin'@'localhost' DEFAULT ROLE app_admin;

GRANT artist_role TO 'artist_user'@'localhost';
ALTER USER 'artist_user'@'localhost' DEFAULT ROLE artist_role;

GRANT gallery_owner_role TO 'gallery_owner_user'@'localhost';
ALTER USER 'gallery_owner_user'@'localhost' DEFAULT ROLE gallery_owner_role;

GRANT member_role TO 'member_user'@'localhost';
ALTER USER 'member_user'@'localhost' DEFAULT ROLE member_role;

GRANT ALL PRIVILEGES ON ArtConnect.* TO app_admin;
GRANT SHOW ROUTINE ON *.* TO 'app_admin'@'localhost';
GRANT SELECT ON mysql.user TO 'app_admin'@'localhost';
show procedure status;


GRANT SELECT ON User_ TO artist_role;
GRANT SELECT ON User_ TO gallery_owner_role;
GRANT SELECT ON User_ TO member_role;

GRANT SELECT ON Gallery TO artist_role;
GRANT SELECT ON Exhibition TO artist_role;
GRANT SELECT ON City TO artist_role;
GRANT SELECT ON Discipline TO artist_role;

GRANT SELECT, INSERT, UPDATE, DELETE ON Artwork TO artist_role;
GRANT SELECT, INSERT, UPDATE, DELETE ON Workshop TO artist_role;


REVOKE SELECT ON Gallery from gallery_owner_role;

grant SELECT, UPDATE, INSERT ON ArtConnect.* to 'member_user'@'localhost';

select * from booking;

grant select on *  to gallery_owner_role;

GRANT SELECT, INSERT, UPDATE, DELETE ON Gallery TO gallery_owner_role;
GRANT SELECT, INSERT, UPDATE, DELETE ON Exhibition TO gallery_owner_role;
GRANT SELECT, INSERT, UPDATE, DELETE ON Artwork TO gallery_owner_role;
GRANT SELECT ON Discipline TO gallery_owner_role;

GRANT SELECT ON Artist TO gallery_owner_role;
GRANT SELECT ON City TO gallery_owner_role;



GRANT SELECT ON Artwork TO member_role;
GRANT SELECT ON Exhibition TO member_role;
GRANT SELECT ON Gallery TO member_role;
GRANT SELECT ON Artist TO member_role;
GRANT SELECT ON Workshop TO member_role;
GRANT SELECT ON City TO member_role;
GRANT SELECT ON Discipline TO member_role;
GRANT SELECT ON Review TO member_role;
GRANT SELECT ON User_ TO member_role;



GRANT SELECT, INSERT ON Community TO member_role;
GRANT SELECT, INSERT ON belongsTo TO member_role;
GRANT SELECT, INSERT ON favouriteDisciplines TO member_role;
GRANT SELECT, INSERT ON booking TO member_role;