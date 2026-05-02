package com.ironhack.helloadvancedjpa.repository;

import com.ironhack.helloadvancedjpa.enums.MovieGenre;
import com.ironhack.helloadvancedjpa.models.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

   List<Movie> findAllByDirector(String director);

   List<Movie> findAllByMovieGenre(MovieGenre genre);

   List<Movie> findAllByYearBetween(Integer startYear, Integer endYear);

//   Optional<Movie> findFirstOrderByRating();

    @Query("SELECT m FROM Movie m ORDER BY m.rating DESC LIMIT 1")
    Movie findTop1BecauseIWantToDoItLikeThisAndIAmYourBoss();

    @Query("SELECT m FROM Movie m ORDER BY m.movieGenre ")
    List<Movie> findAllByTheTitleIWillPAssToThisAndTheGenreIWantToWatchTonight(String title, MovieGenre genre);


    @Query( nativeQuery = true, value = "SELECT * FROM movies WHERE year BETWEEN :startYear AND :endYear")
    List<Movie> returnMeAllMoviesThatAreBetweenTwoYearsCauseIAmIgor(Integer startYear, Integer endYear);


    @Query( "SELECT m FROM Movie m WHERE m.title = :title")
    List<Movie> customFindByTitleQuery(String title);
}
