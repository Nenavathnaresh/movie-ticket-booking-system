package com.moviebooking.service;

import com.moviebooking.domain.model.Theatre;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.TheatreRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TheatreService {

    private final TheatreRepository theatreRepository;

    public TheatreService(TheatreRepository theatreRepository) {
        if (theatreRepository == null){
            throw new IllegalArgumentException("TheatreRepository cannot be null");
        }
        this.theatreRepository = theatreRepository;
    }

    public Theatre addTheatre(Theatre theatre){
        if (theatre == null){
            throw  new IllegalArgumentException("Theatre cannot be null");
        }
        theatreRepository.save(theatre);
        return theatre;
    }

    public Theatre getTheatreById(UUID theatreId){
        if (theatreId == null){
            throw new IllegalArgumentException("TheatreId cannot be null");
        }
        return theatreRepository.findById(theatreId).orElseThrow(()-> new ResourceNotFoundException("Theatre is not found with ID " + theatreId));
    }

    public Theatre getTheatreByName(String name){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        return theatreRepository.findByName(name.trim()).orElseThrow(()-> new ResourceNotFoundException("Theatre is not found with name " + name));
    }

    public List<Theatre> getTheatresByCity(String city){
        if (city == null || city.isBlank()){
            throw new IllegalArgumentException("City cannot be null or blank");
        }
        return theatreRepository.findByCity(city.trim());
    }

    public List<Theatre> getAllTheatres(){
        return theatreRepository.findAll();
    }
}
