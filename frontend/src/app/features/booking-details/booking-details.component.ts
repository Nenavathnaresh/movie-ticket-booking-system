
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { PaymentService } from '../../core/services/payment.service';
import { BookingDetailsResponse } from '../../core/models/booking.model';

@Component({
  selector: 'app-booking-details',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './booking-details.component.html',
  styleUrl: './booking-details.component.css'
})
export class BookingDetailsComponent implements OnInit {

  booking: BookingDetailsResponse | null = null;

  isLoading = true;
  isUpdating = false;
  errorMessage = '';
  actionError = '';
  actionMessage = '';
  transactionId = '';

  constructor(
    private route: ActivatedRoute,
    private authService: AuthService,
    private bookingService: BookingService,
    private paymentService: PaymentService
  ) { }

  ngOnInit(): void {
    this.loadBookingDetails();
  }

  loadBookingDetails(): void {
    const bookingId = this.route.snapshot.paramMap.get('bookingId');
    const currentUser = this.authService.getCurrentUser();

    if (!bookingId) {
      this.errorMessage = 'Invalid booking ID.';
      this.isLoading = false;
      return;
    }

    if (!currentUser?.userId) {
      this.errorMessage = 'Please log in to view booking details.';
      this.isLoading = false;
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.bookingService
      .getBookingDetails(currentUser.userId, bookingId)
      .subscribe({
        next: (response) => {
          if (response.success && response.data) {
            this.booking = response.data;
            if (!this.transactionId) {
              this.transactionId = `TXN-${Date.now()}`;
            }
          } else {
            this.errorMessage =
              response.message || 'Unable to load booking details.';
          }

          this.isLoading = false;
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message ||
            'Something went wrong while loading booking details.';

          this.isLoading = false;
        }
      });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'CONFIRMED':
        return 'status-confirmed';
      case 'PENDING':
        return 'status-pending';
      case 'CANCELLED':
        return 'status-cancelled';
      case 'FAILED':
        return 'status-failed';
      default:
        return '';
    }
  }

  formatDate(date: string | null | undefined): string {
    if (!date) {
      return 'Not available';
    }

    return new Date(date).toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatTime(date: string | null | undefined): string {
    if (!date) {
      return 'Not available';
    }

    return new Date(date).toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatAmount(amount: number | null | undefined): string {
    return (amount ?? 0).toLocaleString('en-IN', {
      style: 'currency',
      currency: 'INR'
    });
  }

  retry(): void {
    this.loadBookingDetails();
  }

  get isAdmin(): boolean {
    return (this.authService.getCurrentUser()?.role ?? '').toUpperCase().includes('ADMIN');
  }

  cancelBooking(): void {
    const currentUser = this.authService.getCurrentUser();
    if (!this.booking || !currentUser?.userId || this.isUpdating) {
      return;
    }

    this.isUpdating = true;
    this.actionError = '';
    this.actionMessage = '';

    this.bookingService.cancelBooking(currentUser.userId, this.booking.bookingId).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Booking cancelled successfully.';
          this.loadBookingDetails();
        } else {
          this.actionError = response.message || 'Unable to cancel booking.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.actionError = error.error?.message || 'Failed to cancel booking.';
      }
    });
  }

  markPaymentSuccess(): void {
    const paymentId = this.booking?.payment?.paymentId;
    if (!paymentId || !this.transactionId.trim() || this.isUpdating) {
      return;
    }

    this.isUpdating = true;
    this.actionError = '';
    this.actionMessage = '';

    this.paymentService.markPaymentSuccess(paymentId, {
      transactionId: this.transactionId.trim()
    }).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Payment marked as successful.';
          this.loadBookingDetails();
        } else {
          this.actionError = response.message || 'Unable to mark payment as successful.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.actionError = error.error?.message || 'Failed to verify payment.';
      }
    });
  }

  markPaymentFailure(): void {
    const paymentId = this.booking?.payment?.paymentId;
    if (!paymentId || this.isUpdating) {
      return;
    }

    this.isUpdating = true;
    this.actionError = '';
    this.actionMessage = '';

    this.paymentService.markPaymentFailure(paymentId).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Payment marked as failed.';
          this.loadBookingDetails();
        } else {
          this.actionError = response.message || 'Unable to mark payment as failed.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.actionError = error.error?.message || 'Failed to update payment status.';
      }
    });
  }
}
