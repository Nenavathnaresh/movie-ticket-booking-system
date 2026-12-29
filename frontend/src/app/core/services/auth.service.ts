
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

import {
  BehaviorSubject,
  Observable,
  throwError,
  catchError,
  finalize,
  shareReplay,
  tap
} from 'rxjs';

import { environment } from '../../../environments/environment';

import { ApiResponse } from '../models/api-response.model';

import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  RefreshTokenRequest,
  RefreshTokenResponse,
  LogoutRequest
} from '../models/auth.model';

import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl = environment.apiUrl;

  private readonly ACCESS_TOKEN_KEY = 'accessToken';
  private readonly REFRESH_TOKEN_KEY = 'refreshToken';
  private readonly USER_KEY = 'currentUser';

  private refreshInProgress$:
    Observable<ApiResponse<RefreshTokenResponse>> | null = null;

  private currentUserSubject =
    new BehaviorSubject<LoginResponse | null>(this.getStoredUser());

  currentUser$ = this.currentUserSubject.asObservable();

  private authenticatedSubject =
    new BehaviorSubject<boolean>(!!this.getAccessToken());

  isAuthenticated$ = this.authenticatedSubject.asObservable();

  constructor(private http: HttpClient) { }

  // REGISTER

  register(request: RegisterRequest): Observable<ApiResponse<User>> {

    return this.http.post<ApiResponse<User>>(
      `${this.apiUrl}/users/register`,
      request
    );
  }

  // LOGIN

  login(request: LoginRequest): Observable<ApiResponse<LoginResponse>> {

    return this.http.post<ApiResponse<LoginResponse>>(
      `${this.apiUrl}/auth/login`,
      request
    ).pipe(
      tap(response => {
        if (response.success && response.data) {
          this.saveSession(response.data);
        }
      })
    );
  }

  // REFRESH TOKEN

  refreshSession(): Observable<ApiResponse<RefreshTokenResponse>> {

    if (this.refreshInProgress$) {
      return this.refreshInProgress$;
    }

    const refreshToken = this.getRefreshToken();

    if (!refreshToken) {
      this.clearSession();

      return throwError(
        () => new Error('Refresh token not found')
      );
    }

    const request: RefreshTokenRequest = {
      refreshToken
    };

    this.refreshInProgress$ = this.http.post<
      ApiResponse<RefreshTokenResponse>
    >(
      `${this.apiUrl}/auth/refresh`,
      request
    ).pipe(
      tap(response => {
        if (response.success && response.data) {
          this.updateTokens(response.data);
        } else {
          throw new Error('Unable to refresh session');
        }
      }),

      catchError(error => {
        this.clearSession();
        return throwError(() => error);
      }),

      finalize(() => {
        this.refreshInProgress$ = null;
      }),

      shareReplay({
        bufferSize: 1,
        refCount: false
      })
    );

    return this.refreshInProgress$;
  }

  // LOGOUT

  logout(): Observable<ApiResponse<void>> {

    const accessToken = this.getAccessToken();
    const refreshToken = this.getRefreshToken();

    if (!accessToken || !refreshToken) {
      this.clearSession();

      return throwError(
        () => new Error('No active session found')
      );
    }

    const request: LogoutRequest = {
      refreshToken
    };

    const headers = new HttpHeaders({
      Authorization: `Bearer ${accessToken}`
    });

    return this.http.post<ApiResponse<void>>(
      `${this.apiUrl}/auth/logout`,
      request,
      { headers }
    ).pipe(
      finalize(() => this.clearSession())
    );
  }

  // SAVE SESSION

  private saveSession(response: LoginResponse): void {

    sessionStorage.setItem(
      this.ACCESS_TOKEN_KEY,
      response.token
    );

    sessionStorage.setItem(
      this.REFRESH_TOKEN_KEY,
      response.refreshToken
    );

    sessionStorage.setItem(
      this.USER_KEY,
      JSON.stringify(response)
    );

    this.currentUserSubject.next(response);
    this.authenticatedSubject.next(true);
  }

  // UPDATE TOKENS AFTER REFRESH

  private updateTokens(response: RefreshTokenResponse): void {

    sessionStorage.setItem(
      this.ACCESS_TOKEN_KEY,
      response.token
    );

    sessionStorage.setItem(
      this.REFRESH_TOKEN_KEY,
      response.refreshToken
    );

    const currentUser = this.currentUserSubject.value;

    if (currentUser) {

      const updatedUser: LoginResponse = {
        ...currentUser,
        token: response.token,
        tokenType: response.tokenType,
        refreshToken: response.refreshToken
      };

      sessionStorage.setItem(
        this.USER_KEY,
        JSON.stringify(updatedUser)
      );

      this.currentUserSubject.next(updatedUser);
    }

    this.authenticatedSubject.next(true);
  }

  // GET ACCESS TOKEN

  getAccessToken(): string | null {

    return sessionStorage.getItem(this.ACCESS_TOKEN_KEY);
  }

  // GET REFRESH TOKEN

  getRefreshToken(): string | null {

    return sessionStorage.getItem(this.REFRESH_TOKEN_KEY);
  }

  // GET CURRENT USER

  getCurrentUser(): LoginResponse | null {

    return this.currentUserSubject.value;
  }

  // AUTHENTICATION STATUS

  isLoggedIn(): boolean {

    return !!this.getAccessToken();
  }

  // RESTORE USER FROM SESSION STORAGE

  private getStoredUser(): LoginResponse | null {

    const storedUser = sessionStorage.getItem(this.USER_KEY);

    if (!storedUser) {
      return null;
    }

    try {
      return JSON.parse(storedUser) as LoginResponse;
    } catch {
      sessionStorage.removeItem(this.USER_KEY);
      return null;
    }
  }

  // CLEAR SESSION

  clearSession(): void {

    sessionStorage.removeItem(this.ACCESS_TOKEN_KEY);
    sessionStorage.removeItem(this.REFRESH_TOKEN_KEY);
    sessionStorage.removeItem(this.USER_KEY);

    this.currentUserSubject.next(null);
    this.authenticatedSubject.next(false);
  }

  updateCurrentUserProfile(user: User): void {

    const currentUser = this.currentUserSubject.value;

    if (!currentUser) return;

    const updatedUser: LoginResponse = {
      ...currentUser,
      name: user.name,
      email: user.email
    };

    sessionStorage.setItem(
      this.USER_KEY,
      JSON.stringify(updatedUser)
    );

    this.currentUserSubject.next(updatedUser);
  }
}
