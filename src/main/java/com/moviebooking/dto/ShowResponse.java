package com.moviebooking.dto;

import com.moviebooking.domain.enums.ScreenType;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShowResponse {
    private final UUID showId;
    private final UUID movieId;
    private final String movieTitle;
    private final int durationInMinutes;
    private final UUID theatreId;
    private final String theatreName;
    private final String city;
    private final UUID screenId;
    private final String screenName;
    private final ScreenType screenType;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public ShowResponse(
            UUID showId,
            UUID movieId,
            String movieTitle,
            int durationInMinutes,
            UUID theatreId,
            String theatreName,
            String city,
            UUID screenId,
            String screenName,
            ScreenType screenType,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        this.showId = showId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.durationInMinutes = durationInMinutes;
        this.theatreId = theatreId;
        this.theatreName = theatreName;
        this.city = city;
        this.screenId = screenId;
        this.screenName = screenName;
        this.screenType = screenType;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public UUID getShowId() {
        return showId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public UUID getMovieId() {
        return movieId;
    }

    public UUID getTheatreId() {
        return theatreId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public String getTheatreName() {
        return theatreName;
    }

    public String getCity() {
        return city;
    }

    public String getScreenName() {
        return screenName;
    }

    public ScreenType getScreenType() {
        return screenType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
