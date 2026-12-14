-- CineMood teaching schema for MySQL 8+
CREATE DATABASE IF NOT EXISTS cinemood CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE cinemood;

CREATE TABLE IF NOT EXISTS app_users (
  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  display_name VARCHAR(80) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='app_users' AND COLUMN_NAME='password_hash')=0, 'ALTER TABLE app_users ADD COLUMN password_hash VARCHAR(512) NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='app_users' AND COLUMN_NAME='email_verified')=0, 'ALTER TABLE app_users ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT TRUE', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='app_users' AND COLUMN_NAME='role')=0, 'ALTER TABLE app_users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''USER''', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
CREATE TABLE IF NOT EXISTS movies (
  movie_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(180) NOT NULL,
  release_year SMALLINT,
  runtime_minutes SMALLINT,
  catalogue_rating DECIMAL(3,1),
  synopsis TEXT,
  poster_url VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_movie_title_year UNIQUE (title, release_year),
  CONSTRAINT chk_movie_year CHECK (release_year IS NULL OR release_year BETWEEN 1888 AND 2100),
  CONSTRAINT chk_movie_runtime CHECK (runtime_minutes IS NULL OR runtime_minutes > 0),
  CONSTRAINT chk_catalogue_rating CHECK (catalogue_rating IS NULL OR catalogue_rating BETWEEN 0 AND 10),
  INDEX idx_movies_title (title), INDEX idx_movies_year (release_year)
);

-- Migrate the original classroom movies(id,title,release_year) table in place.
SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='id')>0
  AND (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='movie_id')=0,
  'ALTER TABLE movies CHANGE COLUMN id movie_id BIGINT NOT NULL AUTO_INCREMENT', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='runtime_minutes')=0, 'ALTER TABLE movies ADD COLUMN runtime_minutes SMALLINT NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='catalogue_rating')=0, 'ALTER TABLE movies ADD COLUMN catalogue_rating DECIMAL(3,1) NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='synopsis')=0, 'ALTER TABLE movies ADD COLUMN synopsis TEXT NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='poster_url')=0, 'ALTER TABLE movies ADD COLUMN poster_url VARCHAR(500) NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='tmdb_id')=0, 'ALTER TABLE movies ADD COLUMN tmdb_id BIGINT NULL', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND INDEX_NAME='uq_movies_tmdb_id')=0, 'CREATE UNIQUE INDEX uq_movies_tmdb_id ON movies(tmdb_id)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND COLUMN_NAME='created_at')=0, 'ALTER TABLE movies ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND CONSTRAINT_NAME='uq_movie_title_year')=0, 'ALTER TABLE movies ADD CONSTRAINT uq_movie_title_year UNIQUE(title,release_year)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND CONSTRAINT_NAME='chk_movie_year')=0, 'ALTER TABLE movies ADD CONSTRAINT chk_movie_year CHECK(release_year IS NULL OR release_year BETWEEN 1888 AND 2100)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND CONSTRAINT_NAME='chk_movie_runtime')=0, 'ALTER TABLE movies ADD CONSTRAINT chk_movie_runtime CHECK(runtime_minutes IS NULL OR runtime_minutes>0)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND CONSTRAINT_NAME='chk_catalogue_rating')=0, 'ALTER TABLE movies ADD CONSTRAINT chk_catalogue_rating CHECK(catalogue_rating IS NULL OR catalogue_rating BETWEEN 0 AND 10)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND INDEX_NAME='idx_movies_title')=0, 'CREATE INDEX idx_movies_title ON movies(title)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='movies' AND INDEX_NAME='idx_movies_year')=0, 'CREATE INDEX idx_movies_year ON movies(release_year)', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
CREATE TABLE IF NOT EXISTS genres (
  genre_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  genre_name VARCHAR(60) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS movie_genres (
  movie_id BIGINT NOT NULL,
  genre_id BIGINT NOT NULL,
  PRIMARY KEY (movie_id, genre_id),
  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
  FOREIGN KEY (genre_id) REFERENCES genres(genre_id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS favorites (
  user_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, movie_id),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS watchlist (
  user_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, movie_id),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS watch_history (
  user_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  watched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  personal_rating TINYINT,
  PRIMARY KEY (user_id, movie_id),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
  CONSTRAINT chk_personal_rating CHECK (personal_rating IS NULL OR personal_rating BETWEEN 1 AND 5)
);
CREATE TABLE IF NOT EXISTS reviews (
  review_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  movie_id BIGINT NOT NULL,
  score TINYINT NOT NULL,
  review_text VARCHAR(1200) NOT NULL,
  spoiler_flag BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_review_user_movie UNIQUE (user_id, movie_id),
  CONSTRAINT chk_review_score CHECK (score BETWEEN 1 AND 5),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE,
  FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
  INDEX idx_reviews_movie_score (movie_id, score)
);
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='reviews' AND COLUMN_NAME='spoiler_flag')=0, 'ALTER TABLE reviews ADD COLUMN spoiler_flag BOOLEAN NOT NULL DEFAULT FALSE', 'SELECT 1');
PREPARE migrate_stmt FROM @ddl; EXECUTE migrate_stmt; DEALLOCATE PREPARE migrate_stmt;
CREATE TABLE IF NOT EXISTS app_sessions (
  token_hash CHAR(64) PRIMARY KEY,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NOT NULL,
  INDEX idx_sessions_user_expiry (user_id, expires_at),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS feedback (
  feedback_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NULL,
  category ENUM('idea','bug','experience','other') NOT NULL DEFAULT 'other',
  subject VARCHAR(120) NOT NULL,
  message VARCHAR(2000) NOT NULL,
  status ENUM('new','reviewed','in_progress','resolved') NOT NULL DEFAULT 'new',
  admin_reply VARCHAR(1200) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_feedback_status_date (status,created_at),
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS review_votes (
  review_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (review_id,user_id),
  FOREIGN KEY (review_id) REFERENCES reviews(review_id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS review_reports (
  report_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  review_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  reason VARCHAR(500) NOT NULL,
  status ENUM('new','reviewed','dismissed','actioned') NOT NULL DEFAULT 'new',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_review_report_user (review_id,user_id),
  FOREIGN KEY (review_id) REFERENCES reviews(review_id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES app_users(user_id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS catalog_cache (
  cache_key VARCHAR(320) PRIMARY KEY,
  payload JSON NOT NULL,
  cached_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NOT NULL,
  INDEX idx_catalog_cache_expiry (expires_at)
);

INSERT IGNORE INTO app_users(user_id, display_name, email) VALUES (1, 'CineMood Demo', 'demo@cinemood.local');
INSERT IGNORE INTO movies(movie_id,title,release_year,runtime_minutes,catalogue_rating,synopsis) VALUES
(1,'The Dark Knight',2008,152,9.0,'Batman faces a criminal mastermind who creates chaos.'),
(2,'Inception',2010,148,8.8,'A skilled thief enters dreams to complete an unusual mission.'),
(3,'Toy Story',1995,81,8.0,'A group of toys comes to life when humans are away.'),
(4,'Titanic',1997,195,7.9,'Two people fall in love during the ill-fated voyage.'),
(5,'The Grand Budapest Hotel',2014,99,8.1,'A hotel concierge and lobby boy become entangled in an adventure.'),
(6,'Spirited Away',2001,125,8.6,'A young girl enters a world of spirits and must find her way home.');
INSERT IGNORE INTO genres(genre_name) VALUES ('Action'),('Drama'),('Crime'),('Science Fiction'),('Thriller'),('Animation'),('Comedy'),('Family'),('Romance'),('Adventure'),('Fantasy');
INSERT IGNORE INTO movie_genres(movie_id,genre_id)
SELECT m.movie_id,g.genre_id FROM (SELECT 1 movie_id,'Action' genre UNION ALL SELECT 1,'Drama' UNION ALL SELECT 1,'Crime' UNION ALL SELECT 2,'Action' UNION ALL SELECT 2,'Science Fiction' UNION ALL SELECT 2,'Thriller' UNION ALL SELECT 3,'Animation' UNION ALL SELECT 3,'Comedy' UNION ALL SELECT 3,'Family' UNION ALL SELECT 4,'Drama' UNION ALL SELECT 4,'Romance' UNION ALL SELECT 5,'Comedy' UNION ALL SELECT 5,'Adventure' UNION ALL SELECT 6,'Animation' UNION ALL SELECT 6,'Fantasy' UNION ALL SELECT 6,'Adventure') seed JOIN movies m ON m.movie_id=seed.movie_id JOIN genres g ON g.genre_name=seed.genre;

CREATE OR REPLACE VIEW movie_review_summary AS
SELECT m.movie_id,m.title,m.release_year,COUNT(r.review_id) review_count,ROUND(AVG(r.score),2) average_user_score
FROM movies m LEFT JOIN reviews r ON r.movie_id=m.movie_id GROUP BY m.movie_id,m.title,m.release_year;

DROP PROCEDURE IF EXISTS add_movie;
DELIMITER $$
CREATE PROCEDURE add_movie(IN p_title VARCHAR(180), IN p_year SMALLINT, IN p_runtime SMALLINT, IN p_rating DECIMAL(3,1), OUT p_movie_id BIGINT)
BEGIN
  INSERT INTO movies(title,release_year,runtime_minutes,catalogue_rating) VALUES(p_title,p_year,p_runtime,p_rating);
  SET p_movie_id=LAST_INSERT_ID();
END$$
DROP FUNCTION IF EXISTS user_watched_count$$
CREATE FUNCTION user_watched_count(p_user_id BIGINT) RETURNS INT READS SQL DATA
BEGIN
  DECLARE result_count INT;
  SELECT COUNT(*) INTO result_count FROM watch_history WHERE user_id=p_user_id;
  RETURN result_count;
END$$
DROP PROCEDURE IF EXISTS list_movies_for_genre$$
CREATE PROCEDURE list_movies_for_genre(IN p_genre_name VARCHAR(60))
BEGIN
  DECLARE finished BOOLEAN DEFAULT FALSE;
  DECLARE current_title VARCHAR(180);
  DECLARE movie_cursor CURSOR FOR
    SELECT m.title FROM movies m JOIN movie_genres mg ON mg.movie_id=m.movie_id JOIN genres g ON g.genre_id=mg.genre_id WHERE g.genre_name=p_genre_name ORDER BY m.title;
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished=TRUE;
  OPEN movie_cursor;
  read_loop: LOOP
    FETCH movie_cursor INTO current_title;
    IF finished THEN LEAVE read_loop; END IF;
    SELECT current_title AS movie_title;
  END LOOP;
  CLOSE movie_cursor;
END$$
DROP TRIGGER IF EXISTS review_to_watch_history$$
CREATE TRIGGER review_to_watch_history AFTER INSERT ON reviews FOR EACH ROW
BEGIN
  INSERT INTO watch_history(user_id,movie_id,personal_rating) VALUES(NEW.user_id,NEW.movie_id,NEW.score)
  ON DUPLICATE KEY UPDATE personal_rating=NEW.score;
END$$
DELIMITER ;
