package com.ironhack.helloadvancedjpa.demo;

import com.ironhack.helloadvancedjpa.enums.MovieGenre;
import com.ironhack.helloadvancedjpa.models.Movie;
import com.ironhack.helloadvancedjpa.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Profile("demo")
public class DataLoader implements CommandLineRunner {

    private final MovieRepository movieRepository;


    @Override
    public void run(String[] args) throws Exception {

        var faker = new Faker();

        var movies = movieRepository.findAll();
        System.out.println("Print all movies:");
        for(Movie movie : movies){
            System.out.println(movie);
        }
        if (movies.size() == 0){
            var movie1 = new Movie("Inception", "Nolan", MovieGenre.THRILLER, 2012,9.0);
            var movieRandom1 = new Movie(faker.movie().name(),
                    faker.oscarMovie().actor(), MovieGenre.HORROR, 2027,
                    faker.number().randomDouble(1, 0, 10));
            var movieRandom2 = new Movie(faker.movie().name(),
                    faker.oscarMovie().actor(), MovieGenre.COMEDY, 2027,
                    faker.number().randomDouble(1, 0, 10));
            var movieRandom3 = new Movie(faker.movie().name(),
                    faker.oscarMovie().actor(), MovieGenre.THRILLER, 2027,
                    faker.number().randomDouble(1, 0, 10));

            movieRepository.save(movie1);
            movieRepository.save(movieRandom1);
            movieRepository.save(movieRandom2);
            movieRepository.save(movieRandom3);
            System.out.println("All movies saved!");
            movies = movieRepository.findAll();
            System.out.println("Print all movies:");
            for(Movie movie : movies){
                System.out.println(movie);
            }


            System.out.println("All movies by Nolan");
            var moviesByNolan = movieRepository.findAllByDirector("Nolan");
            System.out.println(moviesByNolan);

            System.out.println("All movies Thriller");
            var moviesByThriller = movieRepository.findAllByMovieGenre(MovieGenre.THRILLER);
            System.out.println(moviesByThriller);

            System.out.println("All movies between 2020 and 2029");
            var moviesBetween = movieRepository.returnMeAllMoviesThatAreBetweenTwoYearsCauseIAmIgor(2020, 2029);
            System.out.println(moviesBetween);

            System.out.println("First movie by rating");
            var firstMovie = movieRepository.findTop1BecauseIWantToDoItLikeThisAndIAmYourBoss();
            System.out.println(firstMovie);
        }

    }
}
