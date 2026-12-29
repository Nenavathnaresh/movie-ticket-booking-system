export interface ShowResponse {
    showId: string;
    movieId: string;
    movieTitle: string;
    durationInMinutes: number;
    theatreId: string;
    theatreName: string;
    city: string;
    screenId: string;
    screenName: string;
    screenType: string;
    startTime: string;
    endTime: string;
}

export interface ShowFilterParams {
    movieTitle?: string;
    city?: string;
    date?: string;
}
