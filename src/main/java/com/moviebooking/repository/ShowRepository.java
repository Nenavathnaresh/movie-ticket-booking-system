package com.moviebooking.repository;

import com.moviebooking.domain.model.Movie;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.User;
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
        shows.add(show);
    }

    public List<Show> findByScreen(Screen screen){
        if (screen == null){
            throw new IllegalArgumentException("screen cannot be null");
        }
        return shows.stream().filter(show -> show.getScreen().equals(screen)).toList();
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
            throw new IllegalArgumentException("ShowId ID can't be null");
        }
        return shows.stream().filter(user -> user.getId().equals(showId)).findFirst();
    }

    public List<Show> findByMovie(Movie movie){
        if (movie == null){
            throw new IllegalArgumentException("Movie can not be null");
        }
        return  shows.stream().filter(show -> show.getMovie().equals(movie)).toList();
    }
    public List<Show> findByDate(LocalDate date){
        if (date == null){
            throw new IllegalArgumentException("Date cann't be null");
        }
        return  shows.stream().filter(show -> show.getStartTime().toLocalDate().equals(date)).toList();
    }
}
