import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import {
  InitiatePaymentRequest,
  MarkPaymentSuccessRequest,
  PaymentResponse
} from '../models/booking.model';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  initiatePayment(
    request: InitiatePaymentRequest
  ): Observable<ApiResponse<PaymentResponse>> {
    return this.http.post<ApiResponse<PaymentResponse>>(
      `${this.apiUrl}/payments`,
      request
    );
  }

  markPaymentSuccess(
    paymentId: string,
    request: MarkPaymentSuccessRequest
  ): Observable<ApiResponse<PaymentResponse>> {
    return this.http.post<ApiResponse<PaymentResponse>>(
      `${this.apiUrl}/payments/${paymentId}/success`,
      request
    );
  }

  markPaymentFailure(
    paymentId: string
  ): Observable<ApiResponse<PaymentResponse>> {
    return this.http.post<ApiResponse<PaymentResponse>>(
      `${this.apiUrl}/payments/${paymentId}/failure`,
      {}
    );
  }
}
