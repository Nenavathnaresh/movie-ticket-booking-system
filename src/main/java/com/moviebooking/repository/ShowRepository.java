package com.moviebooking.repository;

import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Show;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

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
}
