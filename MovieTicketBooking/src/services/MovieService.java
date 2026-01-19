package services;

import models.Movie;

import java.util.LinkedHashMap;
import java.util.Map;

public class MovieService {
    private LinkedHashMap<Integer, Movie> movies = new LinkedHashMap<>();

    public MovieService() {
        // Sample movies
        movies.put(101, new Movie(101, "Inception", "Sci-Fi", 3, 250.0));
        movies.put(102, new Movie(102, "Dangal", "Drama", 0, 180.0));
        movies.put(103, new Movie(103, "Avengers", "Action", 5, 300.0));
    }

    public void displayMovies() {
        System.out.println("\n--- Available Movies ---");
        for (Movie movie : movies.values()) {
            movie.displayMovieDetails();
        }
    }

    public Movie getMovieById(int id) {
        return movies.get(id);
    }
}