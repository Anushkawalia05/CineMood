USE cinemood;

-- Selection, projection and sorting
SELECT title,release_year,runtime_minutes FROM movies WHERE runtime_minutes<120 ORDER BY release_year DESC;

-- Join across the movie/genre many-to-many relationship
SELECT m.title,g.genre_name FROM movies m JOIN movie_genres mg ON mg.movie_id=m.movie_id JOIN genres g ON g.genre_id=mg.genre_id ORDER BY m.title,g.genre_name;

-- Aggregate, GROUP BY and HAVING
SELECT g.genre_name,COUNT(*) movie_count,ROUND(AVG(m.catalogue_rating),2) avg_rating
FROM genres g JOIN movie_genres mg ON mg.genre_id=g.genre_id JOIN movies m ON m.movie_id=mg.movie_id
GROUP BY g.genre_id,g.genre_name HAVING COUNT(*)>=2 ORDER BY avg_rating DESC;

-- Nested query: above-catalogue-average movies
SELECT title,catalogue_rating FROM movies WHERE catalogue_rating>(SELECT AVG(catalogue_rating) FROM movies);

-- UNION, INTERSECT and EXCEPT (MySQL 8.0.31+ for INTERSECT/EXCEPT)
SELECT movie_id FROM favorites WHERE user_id=1 UNION SELECT movie_id FROM watchlist WHERE user_id=1;
SELECT movie_id FROM favorites WHERE user_id=1 INTERSECT SELECT movie_id FROM watch_history WHERE user_id=1;
SELECT movie_id FROM watchlist WHERE user_id=1 EXCEPT SELECT movie_id FROM watch_history WHERE user_id=1;

-- View and subquery-based review report
SELECT * FROM movie_review_summary ORDER BY average_user_score DESC;
SELECT title FROM movies WHERE movie_id IN (SELECT movie_id FROM reviews WHERE score>=4);

-- Transaction example: keep two related collection changes together
START TRANSACTION;
INSERT IGNORE INTO favorites(user_id,movie_id) VALUES(1,2);
INSERT IGNORE INTO watchlist(user_id,movie_id) VALUES(1,2);
COMMIT;
-- Use ROLLBACK instead of COMMIT to undo the pending transaction.

-- Index inspection and procedure/function examples
SHOW INDEX FROM movies;
CALL add_movie('Sample Practical Movie',2025,110,7.5,@new_movie_id);
SELECT @new_movie_id;
SELECT user_watched_count(1);
CALL list_movies_for_genre('Drama');

-- DDL examples for the lab notebook (use the ALTER/DROP carefully on a practice database)
-- ALTER TABLE movies ADD COLUMN content_rating VARCHAR(10);
-- ALTER TABLE movies DROP COLUMN content_rating;
-- DROP VIEW movie_review_summary;

-- DCL illustration (create the account first and replace the example password locally)
-- CREATE USER 'cinemood_reader'@'localhost' IDENTIFIED BY 'choose-a-local-password';
-- GRANT SELECT ON cinemood.* TO 'cinemood_reader'@'localhost';
-- REVOKE SELECT ON cinemood.* FROM 'cinemood_reader'@'localhost';
