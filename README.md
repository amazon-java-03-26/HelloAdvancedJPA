<!-- # Java Bootcamp - Week 7, Day 2: Querying with Spring Data JPA -->

## Learning Objectives

By the end of this session, you will be able to:

- Write **derived query methods** that Spring generates from method names
- Use `@Query` to write custom **JPQL** queries
- Use `@Query` with `nativeQuery = true` for raw **SQL** queries
- Apply **named** and **positional** parameters in queries
- Combine query methods with **Controller** and **Service** endpoints
- Test filtered and aggregated query results with Postman

---

## 1. Theory — Querying Beyond Basic CRUD

### The problem

Yesterday you learned that `JpaRepository` gives you `findAll()`, `findById()`, `save()`, and `deleteById()` for free. But what if you need to:

- Find all movies by a specific director?
- Search for movies whose title contains a keyword?
- Get the average rating grouped by genre?

You need **custom queries**. Spring Data JPA gives you three ways to write them, from easiest to most flexible:

### 1. Derived query methods (method-name magic)

Spring reads your method name and **generates the SQL for you**:

```java
List<Movie> findByDirector(String director);
List<Movie> findByGenre(String genre);
List<Movie> findByTitleContaining(String keyword);
List<Movie> findByRatingGreaterThan(Double rating);
```

| **Keyword** | **Example** | **Generated SQL** |
|---------|---------|---------------|
| `findBy` | `findByDirector(...)` | `WHERE director = ?` |
| `Containing` | `findByTitleContaining(...)` | `WHERE title LIKE '%?%'` |
| `GreaterThan` | `findByRatingGreaterThan(...)` | `WHERE rating > ?` |
| `Between` | `findByYearBetween(...)` | `WHERE year BETWEEN ? AND ?` |
| `OrderBy` | `findByGenreOrderByRatingDesc(...)` | `WHERE genre = ? ORDER BY rating DESC` |
| `And` / `Or` | `findByGenreAndRatingGreaterThan(...)` | `WHERE genre = ? AND rating > ?` |

### 2. JPQL — Java Persistence Query Language

When method names get too long or you need aggregations, use `@Query` with JPQL:

```java
@Query("SELECT m FROM Movie m WHERE m.rating > :minRating ORDER BY m.rating DESC")
List<Movie> findTopRated(@Param("minRating") Double minRating);
```

- JPQL uses **entity field names** (e.g., `m.rating`), not database column names.
- Think of it as "SQL for Java objects."

### 3. Native SQL

For database-specific features or complex queries, use raw SQL:

```java
@Query(value = "SELECT genre, AVG(rating) FROM movie GROUP BY genre", nativeQuery = true)
List<Object[]> findAverageRatingByGenre();
```

- Set `nativeQuery = true` to tell Spring this is raw SQL.
- Uses **actual column names** from the database, not entity field names.

### Named vs Positional parameters

| **Type** | **Syntax** | **Example** |
|------|--------|---------|
| Named | `:paramName` + `@Param("paramName")` | `WHERE m.genre = :genre` |
| Positional | `?1`, `?2`, ... | `WHERE m.genre = ?1` |

Named parameters are more readable and less error-prone — prefer them.

---

## 2. Live-Coding Demo — Movie Catalog API

We'll extend a CRUD API for a **movie catalog** by adding custom queries, JPQL, and native SQL.

### Step 1: Database setup

```sql
CREATE DATABASE movie_catalog;
USE movie_catalog;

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

### Step 2: Entity

```java
import jakarta.persistence.*;

@Entity
@Table(name = "movie")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String director;
    private String genre;

    @Column(name = "release_year")
    private Integer releaseYear;

    private Double rating;

    public Movie() {}

    public Movie(String title, String director, String genre, Integer releaseYear, Double rating) {
        this.title = title;
        this.director = director;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.rating = rating;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}
```

Note: `release_year` in the database maps to `releaseYear` in Java using `@Column(name = "release_year")`.

### Step 3: Repository with derived queries

```java
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Derived query methods — Spring generates the SQL from the method name
    List<Movie> findByDirector(String director);
    List<Movie> findByGenre(String genre);
    List<Movie> findByTitleContaining(String keyword);
    List<Movie> findByRatingGreaterThan(Double rating);
    List<Movie> findByReleaseYearBetween(Integer startYear, Integer endYear);
    List<Movie> findByGenreOrderByRatingDesc(String genre);
}
```

Each method name follows the convention: `findBy` + field name + keyword. Spring auto-generates the implementation.

### Step 4: Repository with `@Query` (JPQL)

Add these methods to the same repository:

```java
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// ... inside MovieRepository:

    // JPQL — uses entity field names
    @Query("SELECT m FROM Movie m WHERE m.rating >= :minRating ORDER BY m.rating DESC")
    List<Movie> findTopRated(@Param("minRating") Double minRating);

    // JPQL — count movies per director
    @Query("SELECT m.director, COUNT(m) FROM Movie m GROUP BY m.director")
    List<Object[]> countMoviesByDirector();
```

- `SELECT m FROM Movie m` — `Movie` is the **entity class name**, not the table name.
- `m.rating` — `rating` is the **Java field name**, not the column name.

### Step 5: Repository with native SQL

```java
// ... inside MovieRepository:

    // Native SQL — uses actual table/column names
    @Query(value = "SELECT genre, AVG(rating) AS avg_rating FROM movie GROUP BY genre ORDER BY avg_rating DESC", nativeQuery = true)
    List<Object[]> findAverageRatingByGenre();

    // Native SQL with a named parameter
    @Query(value = "SELECT * FROM movie WHERE release_year >= :year", nativeQuery = true)
    List<Movie> findMoviesSinceYear(@Param("year") Integer year);
```

- `nativeQuery = true` switches from JPQL to raw SQL.
- Column names here are `release_year` and `rating` (the actual DB names).

### Step 6: Service layer

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // Basic CRUD
    public List<Movie> getAllMovies() { return movieRepository.findAll(); }
    public Optional<Movie> getMovieById(Long id) { return movieRepository.findById(id); }
    public Movie createMovie(Movie movie) { return movieRepository.save(movie); }
    public void deleteMovie(Long id) { movieRepository.deleteById(id); }

    // Derived queries
    public List<Movie> getMoviesByDirector(String director) {
        return movieRepository.findByDirector(director);
    }

    public List<Movie> getMoviesByGenre(String genre) {
        return movieRepository.findByGenre(genre);
    }

    public List<Movie> searchByTitle(String keyword) {
        return movieRepository.findByTitleContaining(keyword);
    }

    public List<Movie> getMoviesRatedAbove(Double rating) {
        return movieRepository.findByRatingGreaterThan(rating);
    }

    public List<Movie> getMoviesBetweenYears(Integer start, Integer end) {
        return movieRepository.findByReleaseYearBetween(start, end);
    }

    // JPQL queries
    public List<Movie> getTopRated(Double minRating) {
        return movieRepository.findTopRated(minRating);
    }

    public List<Object[]> getMovieCountByDirector() {
        return movieRepository.countMoviesByDirector();
    }

    // Native SQL queries
    public List<Object[]> getAverageRatingByGenre() {
        return movieRepository.findAverageRatingByGenre();
    }

    public List<Movie> getMoviesSince(Integer year) {
        return movieRepository.findMoviesSinceYear(year);
    }
}
```

### Step 7: Controller with query endpoints

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    // Basic CRUD
    @GetMapping
    public List<Movie> getAllMovies() { return movieService.getAllMovies(); }

    @GetMapping("/{id}")
    public Optional<Movie> getMovieById(@PathVariable Long id) { return movieService.getMovieById(id); }

    @PostMapping
    public Movie createMovie(@RequestBody Movie movie) { return movieService.createMovie(movie); }

    @DeleteMapping("/{id}")
    public void deleteMovie(@PathVariable Long id) { movieService.deleteMovie(id); }

    // Derived query endpoints
    @GetMapping("/director/{director}")
    public List<Movie> getByDirector(@PathVariable String director) {
        return movieService.getMoviesByDirector(director);
    }

    @GetMapping("/genre/{genre}")
    public List<Movie> getByGenre(@PathVariable String genre) {
        return movieService.getMoviesByGenre(genre);
    }

    @GetMapping("/search")
    public List<Movie> searchByTitle(@RequestParam String keyword) {
        return movieService.searchByTitle(keyword);
    }

    @GetMapping("/rating-above/{rating}")
    public List<Movie> getRatedAbove(@PathVariable Double rating) {
        return movieService.getMoviesRatedAbove(rating);
    }

    @GetMapping("/years")
    public List<Movie> getBetweenYears(@RequestParam Integer start, @RequestParam Integer end) {
        return movieService.getMoviesBetweenYears(start, end);
    }

    // JPQL endpoints
    @GetMapping("/top-rated")
    public List<Movie> getTopRated(@RequestParam Double minRating) {
        return movieService.getTopRated(minRating);
    }

    @GetMapping("/count-by-director")
    public List<Object[]> getCountByDirector() {
        return movieService.getMovieCountByDirector();
    }

    // Native SQL endpoints
    @GetMapping("/avg-rating-by-genre")
    public List<Object[]> getAvgRatingByGenre() {
        return movieService.getAverageRatingByGenre();
    }

    @GetMapping("/since/{year}")
    public List<Movie> getMoviesSince(@PathVariable Integer year) {
        return movieService.getMoviesSince(year);
    }
}
```

### Step 8: Test with Postman

| **Method** | **URL** | **What it does** |
|--------|-----|-------------|
| GET | `/movies` | All movies |
| GET | `/movies/director/Christopher Nolan` | Movies by Nolan |
| GET | `/movies/genre/Sci-Fi` | Sci-Fi movies |
| GET | `/movies/search?keyword=the` | Title search |
| GET | `/movies/rating-above/8.7` | Movies rated > 8.7 |
| GET | `/movies/years?start=2000&end=2020` | Movies from 2000–2020 |
| GET | `/movies/top-rated?minRating=8.5` | JPQL: top-rated movies |
| GET | `/movies/count-by-director` | JPQL: movie count per director |
| GET | `/movies/avg-rating-by-genre` | Native SQL: avg rating per genre |
| GET | `/movies/since/2010` | Native SQL: movies since 2010 |

Check the console — `show-sql=true` lets you see the exact SQL that each method generates.

---

## 3. Guided Practice — Recipe App API

Now it's your turn! Build a recipe API with **custom queries**, **JPQL**, and **native SQL**.

### Scenario

A cooking website needs an API to search and filter recipes. Each recipe has a title, cuisine, difficulty level, prep time, and rating.

### Requirements

1. **Create the database and table:**
   - Database: `recipe_app`
   - Table: `recipe` — columns: `id` (BIGINT, PK, auto-increment), `title` (VARCHAR), `cuisine` (VARCHAR), `difficulty` (VARCHAR — 'Easy', 'Medium', 'Hard'), `prep_time_minutes` (INT), `rating` (DOUBLE)
   - Seed at least 8 recipes across different cuisines and difficulty levels

2. **Create the Entity, configure `application.properties`.**

3. **In the Repository, add derived query methods for:**
   - Find by cuisine
   - Find by difficulty
   - Find by title containing a keyword
   - Find by rating greater than a value
   - Find by prep time between two values
   - Find by cuisine ordered by rating descending

4. **Add JPQL queries with `@Query`:**
   - Find all recipes with rating above a parameter, ordered by rating descending
   - Count recipes per cuisine

5. **Add native SQL queries:**
   - Average rating per difficulty level
   - All recipes with prep time under a given number of minutes

6. **Build the Service and Controller** to expose all queries as GET endpoints.

7. **Test every endpoint with Postman** and verify the SQL output in the console.

---

## Remember

- **Derived queries** let Spring generate SQL from method names — no `@Query` needed for simple filters.
- Keywords like `Containing`, `GreaterThan`, `Between`, `OrderBy`, `And`, `Or` build the WHERE clause.
- **JPQL** uses entity class and field names (not table/column names). Use it for aggregations and complex filters.
- **Native SQL** (`nativeQuery = true`) uses actual table and column names. Use it for DB-specific features.
- **Named parameters** (`:paramName` + `@Param`) are preferred over positional (`?1`) for readability.
- `List<Object[]>` is the return type for aggregation queries that don't map to a single entity.
- Always check the console SQL output (`show-sql=true`) to understand what JPA is generating.

## Additional Resources

- [Derived Query Methods (Baeldung)](https://www.baeldung.com/spring-data-derived-queries)
- [@Query Annotation (Baeldung)](https://www.baeldung.com/spring-data-jpa-query)
- [JPQL Tutorial (Tutorialspoint)](https://www.tutorialspoint.com/jpa/jpa_jpql.htm)
- [Native SQL Queries in Spring JPA (Thorben Janssen)](https://thorben-janssen.com/spring-data-jpa-query-annotation)