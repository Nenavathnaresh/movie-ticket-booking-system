import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import {
  BookingDetailsResponse,
  BookingHistoryParams,
  BookingResponse,
  CreateBookingRequest,
  PageResponse,
  TicketResponse
} from '../models/booking.model';

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  getBookingHistory(
    userId: string,
    filters: BookingHistoryParams = {}
  ): Observable<ApiResponse<PageResponse<BookingResponse>>> {

    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 10)
      .set('sortBy', filters.sortBy ?? 'BOOKING_TIME')
      .set('direction', filters.direction ?? 'DESC');

    if (filters.status) {
      params = params.set('status', filters.status);
    }

    if (filters.fromDate) {
      params = params.set('fromDate', filters.fromDate);
    }

    if (filters.toDate) {
      params = params.set('toDate', filters.toDate);
    }

    return this.http.get<ApiResponse<PageResponse<BookingResponse>>>(
      `${this.apiUrl}/users/${userId}/bookings`,
      { params }
    );
  }

  getBookingDetails(
    userId: string,
    bookingId: string
  ): Observable<ApiResponse<BookingDetailsResponse>> {

    return this.http.get<ApiResponse<BookingDetailsResponse>>(
      `${this.apiUrl}/users/${userId}/bookings/${bookingId}/details`
    );
  }

  createBooking(
    request: CreateBookingRequest
  ): Observable<ApiResponse<BookingResponse>> {

    return this.http.post<ApiResponse<BookingResponse>>(
      `${this.apiUrl}/bookings`,
      request
    );
  }

  getBookingById(
    userId: string,
    bookingId: string
  ): Observable<ApiResponse<BookingResponse>> {

    return this.http.get<ApiResponse<BookingResponse>>(
      `${this.apiUrl}/users/${userId}/bookings/${bookingId}`
    );
  }

  cancelBooking(
    userId: string,
    bookingId: string
  ): Observable<ApiResponse<BookingResponse>> {

    return this.http.post<ApiResponse<BookingResponse>>(
      `${this.apiUrl}/users/${userId}/bookings/${bookingId}/cancel`,
      {}
    );
  }

  getTicketByBookingId(
    bookingId: string
  ): Observable<ApiResponse<TicketResponse>> {

    return this.http.get<ApiResponse<TicketResponse>>(
      `${this.apiUrl}/bookings/${bookingId}/ticket`
    );
  }

  getTicketByNumber(
    ticketNumber: string
  ): Observable<ApiResponse<TicketResponse>> {

    return this.http.get<ApiResponse<TicketResponse>>(
      `${this.apiUrl}/tickets/number/${ticketNumber}`
    );
  }

  getTicketById(
    ticketId: string
  ): Observable<ApiResponse<TicketResponse>> {

    return this.http.get<ApiResponse<TicketResponse>>(
      `${this.apiUrl}/tickets/${ticketId}`
    );
  }
}