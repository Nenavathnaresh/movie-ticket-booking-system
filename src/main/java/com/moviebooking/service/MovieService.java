package com.moviebooking.service;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        if (movieRepository == null) {
            throw new IllegalArgumentException("MovieRepository cannot be null");
        }
        this.movieRepository = movieRepository;
    }

    public Movie addMovie(Movie movie){
        if (movie == null){
            throw  new IllegalArgumentException("Movie cannot be null");
        }
        movieRepository.save(movie);
        return movie;
    }

    public Movie getMovieById(UUID movieId){
        if (movieId == null){
            throw new IllegalArgumentException("MovieId cannot be null");
        }
        return movieRepository.findById(movieId).orElseThrow(()-> new ResourceNotFoundException("Movie is not found with ID " + movieId));
    }


    public Movie getMovieByTitle(String title){
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        return movieRepository.findByTitle(title).orElseThrow(()-> new ResourceNotFoundException("Movie is not found with title " + title));
    }

    public List<Movie> getAllMovies(){
        return movieRepository.findAll();
    }
}
