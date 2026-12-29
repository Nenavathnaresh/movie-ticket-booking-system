import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { MovieResponse } from '../models/movie.model';

@Injectable({
  providedIn: 'root'
})
export class MoviesService {

  constructor(private http: HttpClient) { }

  getAllMovies(): Observable<ApiResponse<MovieResponse[]>> {
    return this.http.get<ApiResponse<MovieResponse[]>>(`${environment.apiUrl}/movies`);
  }

  getMovieById(movieId: string): Observable<ApiResponse<MovieResponse>> {
    return this.http.get<ApiResponse<MovieResponse>>(`${environment.apiUrl}/movies/${movieId}`);
  }
}
