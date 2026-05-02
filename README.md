

```sql
CREATE TABLE movie (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    director VARCHAR(100),
    genre VARCHAR(50),
    release_year INT,
    rating DOUBLE,
    PRIMARY KEY (id)
);

INSERT INTO movie (title, director, genre, release_year, rating) VALUES
('Inception', 'Christopher Nolan', 'Sci-Fi', 2010, 8.8),
('The Dark Knight', 'Christopher Nolan', 'Action', 2008, 9.0),
('Parasite', 'Bong Joon-ho', 'Thriller', 2019, 8.5),
('Spirited Away', 'Hayao Miyazaki', 'Animation', 2001, 8.6),
('Interstellar', 'Christopher Nolan', 'Sci-Fi', 2014, 8.6),
('Your Name', 'Makoto Shinkai', 'Animation', 2016, 8.4),
('The Godfather', 'Francis Ford Coppola', 'Crime', 1972, 9.2),
('Pulp Fiction', 'Quentin Tarantino', 'Crime', 1994, 8.9);
```