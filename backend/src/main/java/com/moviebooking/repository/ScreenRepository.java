package com.moviebooking.repository;

import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Theatre;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ScreenRepository {

    private final List<Screen> screens = new ArrayList<>();

    public void save(Screen screen) {
        if (screen == null){
            throw new IllegalArgumentException("Screen cannot be null");
        }
        boolean alreadyExists = screens.stream()
                .anyMatch(existingScreen -> existingScreen.getId().equals(screen.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Screen already exists");
        }
        boolean duplicateName = screens.stream()
                .anyMatch(existingScreen ->
                        existingScreen.getName().equalsIgnoreCase(screen.getName())
                                && existingScreen.getTheatre().getId()
                                .equals(screen.getTheatre().getId())
                );

        if (duplicateName) {
            throw new IllegalArgumentException(
                    "Screen name already exists in this theatre"
            );
        }
        screens.add(screen);
    }

    public Optional<Screen> findById(UUID id) {
        if (id == null){
            throw new IllegalArgumentException("Screen ID cannot be null");
        }
        return screens.stream().filter(screen -> screen.getId().equals(id)).findFirst();
    }

    public Optional<Screen> findByNameAndTheatre(String name, Theatre theatre) {
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        if (theatre == null){
            throw new IllegalArgumentException("Theatre cannot be null or blank");
        }
        return screens.stream().filter(screen -> screen.getName().equalsIgnoreCase(name.trim()) && screen.getTheatre().getId().equals(theatre.getId())).findFirst();
    }

    public List<Screen> findByTheatre(Theatre theatre) {
        if (theatre == null){
            throw new IllegalArgumentException("Theatre cannot be null");
        }
        return screens.stream().filter(screen -> screen.getTheatre().getId().equals(theatre.getId())).toList();
    }

    public List<Screen> findAll() {
        return List.copyOf(screens);
    }

}
