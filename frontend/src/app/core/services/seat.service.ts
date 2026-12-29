import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { SeatResponse, ShowSeatResponse } from '../models/seat.model';

@Injectable({
  providedIn: 'root'
})
export class SeatService {

  constructor(private http: HttpClient) { }

  getAllSeats(): Observable<ApiResponse<SeatResponse[]>> {
    return this.http.get<ApiResponse<SeatResponse[]>>(`${environment.apiUrl}/seats`);
  }

  getShowSeats(showId: string): Observable<ApiResponse<ShowSeatResponse[]>> {
    return this.http.get<ApiResponse<ShowSeatResponse[]>>(
      `${environment.apiUrl}/shows/${showId}/seats`
    );
  }

  getAvailableShowSeats(showId: string): Observable<ApiResponse<ShowSeatResponse[]>> {
    return this.http.get<ApiResponse<ShowSeatResponse[]>>(
      `${environment.apiUrl}/shows/${showId}/seats/available`
    );
  }
}
