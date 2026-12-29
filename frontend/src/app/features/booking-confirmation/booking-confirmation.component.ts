import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { BookingDetailsResponse } from '../../core/models/booking.model';
import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { PaymentService } from '../../core/services/payment.service';

@Component({
  selector: 'app-booking-confirmation',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './booking-confirmation.component.html',
  styleUrl: './booking-confirmation.component.css'
})
export class BookingConfirmationComponent implements OnInit {

  bookingId = '';
  booking: BookingDetailsResponse | null = null;

  isLoading = true;
  isUpdating = false;
  errorMessage = '';
  actionMessage = '';
  transactionId = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private bookingService: BookingService,
    private paymentService: PaymentService
  ) { }

  ngOnInit(): void {
    this.bookingId = this.route.snapshot.queryParams['bookingId'] ?? '';

    if (!this.bookingId) {
      this.errorMessage = 'Booking reference is missing.';
      this.isLoading = false;
      return;
    }

    this.loadBooking();
  }

  loadBooking(): void {
    const currentUser = this.authService.getCurrentUser();
    if (!currentUser?.userId) {
      this.router.navigate(['/login']);
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.bookingService.getBookingDetails(currentUser.userId, this.bookingId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.booking = response.data;
          if (!this.transactionId) {
            this.transactionId = `TXN-${Date.now()}`;
          }
        } else {
          this.errorMessage = response.message || 'Unable to load booking details.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Failed to load booking confirmation details.';
        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadBooking();
  }

  get isAdmin(): boolean {
    return (this.authService.getCurrentUser()?.role ?? '').toUpperCase().includes('ADMIN');
  }

  get formattedSeats(): string {
    if (!this.booking?.seats?.length) {
      return '—';
    }

    return this.booking.seats
      .map(seat => seat.seatNumber)
      .sort((a, b) => a.localeCompare(b, undefined, { numeric: true }))
      .join(', ');
  }

  get headerTitle(): string {
    switch (this.booking?.bookingStatus) {
      case 'CONFIRMED':
        return 'Booking Confirmed!';
      case 'CANCELLED':
        return 'Booking Cancelled';
      case 'FAILED':
        return 'Payment Failed';
      default:
        return this.booking?.payment?.paymentStatus === 'INITIATED'
          ? 'Payment Initiated'
          : 'Booking Reserved';
    }
  }

  get headerMessage(): string {
    switch (this.booking?.bookingStatus) {
      case 'CONFIRMED':
        return 'Your booking is confirmed. You can view or print your ticket anytime.';
      case 'CANCELLED':
        return 'This booking has been cancelled and the seats have been released.';
      case 'FAILED':
        return 'Payment failed for this booking. Please try booking your seats again.';
      default:
        return this.booking?.payment?.paymentStatus === 'INITIATED'
          ? 'Your payment has been initiated and is awaiting verification. Once approved, your ticket will be generated.'
          : 'Your seats are reserved. Please complete your payment to confirm the booking.';
    }
  }

  get headerIcon(): string {
    switch (this.booking?.bookingStatus) {
      case 'CONFIRMED':
        return '✓';
      case 'CANCELLED':
      case 'FAILED':
        return '✕';
      default:
        return '⏳';
    }
  }

  cancelBooking(): void {
    if (!this.booking || this.isUpdating) {
      return;
    }

    const currentUser = this.authService.getCurrentUser();
    if (!currentUser?.userId) {
      return;
    }

    this.isUpdating = true;
    this.errorMessage = '';
    this.actionMessage = '';

    this.bookingService.cancelBooking(currentUser.userId, this.booking.bookingId).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Booking cancelled successfully.';
          this.loadBooking();
        } else {
          this.errorMessage = response.message || 'Unable to cancel booking.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.errorMessage = error.error?.message || 'Failed to cancel booking.';
      }
    });
  }

  markPaymentSuccess(): void {
    const paymentId = this.booking?.payment?.paymentId;
    if (!paymentId || !this.transactionId.trim() || this.isUpdating) {
      return;
    }

    this.isUpdating = true;
    this.errorMessage = '';
    this.actionMessage = '';

    this.paymentService.markPaymentSuccess(paymentId, {
      transactionId: this.transactionId.trim()
    }).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Payment marked as successful.';
          this.loadBooking();
        } else {
          this.errorMessage = response.message || 'Unable to mark payment as successful.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.errorMessage = error.error?.message || 'Failed to verify payment.';
      }
    });
  }

  markPaymentFailure(): void {
    const paymentId = this.booking?.payment?.paymentId;
    if (!paymentId || this.isUpdating) {
      return;
    }

    this.isUpdating = true;
    this.errorMessage = '';
    this.actionMessage = '';

    this.paymentService.markPaymentFailure(paymentId).subscribe({
      next: (response) => {
        this.isUpdating = false;
        if (response.success) {
          this.actionMessage = 'Payment marked as failed.';
          this.loadBooking();
        } else {
          this.errorMessage = response.message || 'Unable to mark payment as failed.';
        }
      },
      error: (error) => {
        this.isUpdating = false;
        this.errorMessage = error.error?.message || 'Failed to update payment status.';
      }
    });
  }

  formatDate(dateTime: string | null | undefined): string {
    if (!dateTime) {
      return 'Not available';
    }

    return new Date(dateTime).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    });
  }

  formatTime(dateTime: string | null | undefined): string {
    if (!dateTime) {
      return 'Not available';
    }

    return new Date(dateTime).toLocaleTimeString('en-IN', {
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

  printTicket(): void {
    window.print();
  }
}