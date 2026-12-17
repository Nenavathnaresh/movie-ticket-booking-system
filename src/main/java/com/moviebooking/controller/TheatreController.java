package com.moviebooking.controller;

import com.moviebooking.domain.model.Theatre;
import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.TheatreRequest;
import com.moviebooking.dto.TheatreResponse;
import com.moviebooking.mapper.TheatreMapper;
import com.moviebooking.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {
    private final TheatreService theatreService;
    private final TheatreMapper theatreMapper;

    public TheatreController(TheatreService theatreService, TheatreMapper theatreMapper) {
        if (theatreService == null){
            throw new IllegalArgumentException("TheatreService cannot be null");
        }
        if (theatreMapper == null){
            throw new IllegalArgumentException("TheatreMapper cannot be null");
        }
        this.theatreService = theatreService;
        this.theatreMapper = theatreMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TheatreResponse>> addTheatre(
            @Valid @RequestBody TheatreRequest request
    ) {
        Theatre theatre = theatreService.addTheatre(theatreMapper.toEntity(request));
        TheatreResponse theatreResponse = theatreMapper.toResponse(theatre);
        ApiResponse<TheatreResponse> response = ApiResponse.success("Theatre added successfully", theatreResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{theatreId}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreById(@PathVariable UUID theatreId){
        Theatre theatre = theatreService.getTheatreById(theatreId);
        TheatreResponse theatreResponse = theatreMapper.toResponse(theatre);
        ApiResponse<TheatreResponse> response = ApiResponse.success("Theatre retrieved by ID successfully",theatreResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreByName(@PathVariable String name ) {
        Theatre theatre = theatreService.getTheatreByName(name);
        TheatreResponse theatreResponse = theatreMapper.toResponse(theatre);

        ApiResponse<TheatreResponse> response =
                ApiResponse.success("Theatre retrieved by name successfully", theatreResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getTheatreByCity(@PathVariable String city){
        List<Theatre> theatres = theatreService.getTheatresByCity(city);
        List<TheatreResponse> theatreResponses = theatres.stream().map(theatreMapper::toResponse).toList();
        ApiResponse<List<TheatreResponse>> response = ApiResponse.success("Theatres retrieved by city successfully",theatreResponses);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getAllTheatres(){
        List<Theatre> theatres = theatreService.getAllTheatres();
        List<TheatreResponse> theatreResponses = theatres.stream().map(theatreMapper::toResponse).toList();
        ApiResponse<List<TheatreResponse>> response = ApiResponse.success("Theatres retrieved successfully",theatreResponses);
        return ResponseEntity.ok(response);
    }
}
