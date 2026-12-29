
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';

import {
  User,
  UserProfileUpdateRequest,
  ChangePasswordRequest
} from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private readonly apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) { }

  getUserById(userId: string): Observable<ApiResponse<User>> {
    return this.http.get<ApiResponse<User>>(
      `${this.apiUrl}/users/${userId}`
    );
  }

  updateProfile(
    request: UserProfileUpdateRequest
  ): Observable<ApiResponse<User>> {

    return this.http.put<ApiResponse<User>>(
      `${this.apiUrl}/users/profile`,
      request
    );
  }

  changePassword(
    request: ChangePasswordRequest
  ): Observable<ApiResponse<void>> {

    return this.http.put<ApiResponse<void>>(
      `${this.apiUrl}/users/change-password`,
      request
    );
  }
}
