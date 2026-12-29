import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { TheatreResponse } from '../models/theatre.model';

@Injectable({
  providedIn: 'root'
})
export class TheatreService {

  constructor(private http: HttpClient) { }

  getAllTheatres(): Observable<ApiResponse<TheatreResponse[]>> {
    return this.http.get<ApiResponse<TheatreResponse[]>>(`${environment.apiUrl}/theatres`);
  }
}
