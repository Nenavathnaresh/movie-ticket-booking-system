package com.moviebooking.repository;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ShowRepository {
    private final List<Show> shows = new ArrayList<>() ;

    public void save(Show show){
        if (show == null){
            throw new IllegalArgumentException("Show cannot be null");
        }
        boolean alreadyExists = shows.stream().anyMatch(existingShow-> existingShow.getId().equals(show.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Show already exists");
        }
        boolean hasScheduleConflict = shows.stream().anyMatch(existingShow ->
                existingShow.getScreen().getId().equals(show.getScreen().getId())
                        &&
                        existingShow.getStartTime().isBefore(show.getEndTime())
                        &&
                        existingShow.getEndTime().isAfter(show.getStartTime())
        );

        if (hasScheduleConflict) {
            throw new IllegalStateException(
                    "Another show is already scheduled during this time on the same screen"
            );
        }
        shows.add(show);
    }

    public List<Show> findByScreen(Screen screen){
        if (screen == null){
            throw new IllegalArgumentException("screen cannot be null");
        }
        return shows.stream().filter(show -> show.getScreen().getId().equals(screen.getId())).toList();
    }

    public void delete(Show show) {
        if (show == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        shows.remove(show);
    }

    public List<Show> findAll() {
        return List.copyOf(shows);
    }

    public Optional<Show> findById(UUID showId){
        if (showId == null){
            throw new IllegalArgumentException("ShowId ID cannot be null");
        }
        return shows.stream().filter(show -> show.getId().equals(showId)).findFirst();
    }

    public List<Show> findByMovie(Movie movie){
        if (movie == null){
            throw new IllegalArgumentException("Movie can not be null");
        }
        return  shows.stream().filter(show -> show.getMovie().getId().equals(movie.getId())).toList();
    }
    public List<Show> findByDate(LocalDate date){
        if (date == null){
            throw new IllegalArgumentException("Date cann't be null");
        }
        return  shows.stream().filter(show -> show.getStartTime().toLocalDate().equals(date)).toList();
    }
}
