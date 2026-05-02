package com.ironhack.helloadvancedjpa.models;

import com.ironhack.helloadvancedjpa.enums.MovieGenre;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150, nullable = false)
    private String title;
    @Column(length = 100)
    private String director;
    @Enumerated(EnumType.STRING)
    @Column(name = "genre")
    private MovieGenre movieGenre;
    private Integer year;
    private Double rating;

    public Movie(String title, String director, MovieGenre genre, Integer year, Double rating) {
        this.title = title;
        this.director = director;
        this.movieGenre = genre;
        this.year = year;
        this.rating = rating;
    }
}
