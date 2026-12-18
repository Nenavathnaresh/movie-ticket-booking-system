package com.moviebooking.service;

import com.moviebooking.domain.enums.ScreenType;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Theatre;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.ScreenRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreService theatreService;

    public ScreenService(ScreenRepository screenRepository, TheatreService theatreService  ) {
        if (screenRepository == null) {
            throw new IllegalArgumentException("ScreenRepository cannot be null");
        }
        if (theatreService == null) {
            throw new IllegalArgumentException("TheatreService cannot be null");
        }

        this.screenRepository = screenRepository;
        this.theatreService = theatreService;
    }

    public Screen addScreen(
            UUID theatreId,
            String name,
            ScreenType screenType
    ) {
        Theatre theatre = theatreService.getTheatreById(theatreId);
        Screen screen = new Screen(name, screenType, theatre);
        screenRepository.save(screen);
        return screen;
    }

    public Screen getScreenById(UUID screenId){
        if (screenId == null){
            throw new IllegalArgumentException("ScreenId cannot be null");
        }
        return screenRepository.findById(screenId).orElseThrow(()-> new ResourceNotFoundException("ScreenId is not found with ID " + screenId));
    }

    public List<Screen> getScreensByTheatre(UUID theatreId){
        if (theatreId == null){
            throw new IllegalArgumentException("theatreId cannot be null");
        }
        Theatre theatre = theatreService.getTheatreById(theatreId);
        return screenRepository.findByTheatre(theatre);
    }

    public List<Screen> getAllScreens(){
        return screenRepository.findAll();
    }
}
