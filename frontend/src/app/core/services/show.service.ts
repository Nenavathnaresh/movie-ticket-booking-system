import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { ShowFilterParams, ShowResponse } from '../models/show.model';

@Injectable({
  providedIn: 'root'
})
export class ShowService {

  constructor(private http: HttpClient) { }

  getShows(filters: ShowFilterParams = {}): Observable<ApiResponse<ShowResponse[]>> {
    let params = new HttpParams();

    if (filters.movieTitle) {
      params = params.set('movieTitle', filters.movieTitle);
    }

    if (filters.city) {
      params = params.set('city', filters.city);
    }

    if (filters.date) {
      params = params.set('date', filters.date);
    }

    return this.http.get<ApiResponse<ShowResponse[]>>(`${environment.apiUrl}/shows`, { params });
  }

  getShowById(showId: string): Observable<ApiResponse<ShowResponse>> {
    return this.http.get<ApiResponse<ShowResponse>>(`${environment.apiUrl}/shows/${showId}`);
  }
}
