package com.moviebooking.repository;

import com.moviebooking.domain.model.Theatre;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TheatreRepository {

    private final List<Theatre> theatres  = new ArrayList<>();

    public void save(Theatre theatre) {
        if (theatre == null){
            throw new IllegalArgumentException("Theatre cannot be null");
        }
        boolean alreadyExists = theatres.stream()
                .anyMatch(existingTheatre  -> existingTheatre.getId().equals(theatre.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Theatre already exists");
        }
        theatres.add(theatre);
    }

    public Optional<Theatre> findById(UUID id) {
        if (id == null){
            throw new IllegalArgumentException("Theatre ID cannot be null");
        }
        return theatres.stream().filter(theatre -> theatre.getId().equals(id)).findFirst();
    }

    public Optional<Theatre> findByName(String name) {
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("TheaterName cannot be null or blank");
        }
        return theatres.stream().filter(theatre -> theatre.getName().equalsIgnoreCase(name.trim())).findFirst();
    }

    public List<Theatre> findByCity(String city) {
        if (city == null || city.isBlank()){
            throw new IllegalArgumentException("City cannot be null or blank");
        }
        return theatres.stream().filter(theatre -> theatre.getCity().equalsIgnoreCase(city.trim())).toList();
    }

    public List<Theatre> findAll() {
        return List.copyOf(theatres);
    }

}
