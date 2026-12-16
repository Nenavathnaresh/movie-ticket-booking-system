package com.moviebooking.controller;

import com.moviebooking.domain.model.Show;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.ShowResponse;
import com.moviebooking.mapper.ShowMapper;
import com.moviebooking.service.ShowSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ShowController {
    private final ShowSearchService showSearchService;
    private final ShowMapper showMapper;

    public ShowController(ShowSearchService showSearchService, ShowMapper showMapper) {
        if (showSearchService == null){
            throw new IllegalArgumentException("ShowSearchService can not be null");
        }
        if (showMapper == null) {
            throw new IllegalArgumentException("ShowMapper cannot be null");
        }
        this.showSearchService = showSearchService;
        this.showMapper = showMapper;
    }

    @GetMapping("/shows")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShows(
            @RequestParam(required = false) String movieTitle,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) LocalDate date
            ){
        List<Show> shows = showSearchService.searchShows(movieTitle,city,date);
        List<ShowResponse> showResponses = shows.stream().map(showMapper::toResponse).toList();
        ApiResponse<List<ShowResponse>> response = ApiResponse.success("Shows retrieved successfully",showResponses);
        return ResponseEntity.ok(response);
    }
}
