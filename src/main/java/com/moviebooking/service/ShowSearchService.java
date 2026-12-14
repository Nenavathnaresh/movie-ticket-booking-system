package com.moviebooking.service;

import com.moviebooking.domain.model.Show;
import com.moviebooking.repository.ShowRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ShowSearchService {
    private final ShowRepository showRepository;

    public ShowSearchService(ShowRepository showRepository) {
        if (showRepository == null){
            throw new IllegalArgumentException("Show repository can't be null");
        }
        this.showRepository = showRepository;
    }

    public List<Show> searchShows(String movieTitle, String city, LocalDate date) {
        List<Show> filteredShows = showRepository.findAll();
        String normalizedTitle = (movieTitle == null || movieTitle.isBlank()) ? null : movieTitle.trim();
        String normalizedCity = (city == null || city.isBlank()) ? null : city.trim();

        return filteredShows.stream()
                .filter(show -> normalizedTitle == null || show.getMovie().getTitle().equalsIgnoreCase(normalizedTitle))
                .filter(show -> normalizedCity == null || show.getScreen().getTheatre().getCity().equalsIgnoreCase(normalizedCity))
                .filter(show -> date == null || show.getStartTime().toLocalDate().equals(date))
                .toList();
    }
}
