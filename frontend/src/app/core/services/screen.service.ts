import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { ScreenResponse } from '../models/screen.model';

@Injectable({
  providedIn: 'root'
})
export class ScreenService {

  constructor(private http: HttpClient) { }

  getAllScreens(): Observable<ApiResponse<ScreenResponse[]>> {
    return this.http.get<ApiResponse<ScreenResponse[]>>(`${environment.apiUrl}/screens`);
  }

  getScreenById(screenId: string): Observable<ApiResponse<ScreenResponse>> {
    return this.http.get<ApiResponse<ScreenResponse>>(`${environment.apiUrl}/screens/${screenId}`);
  }

  getScreensByTheatre(theatreId: string): Observable<ApiResponse<ScreenResponse[]>> {
    return this.http.get<ApiResponse<ScreenResponse[]>>(
      `${environment.apiUrl}/theatres/${theatreId}/screens`
    );
  }
}
