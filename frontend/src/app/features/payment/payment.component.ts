import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  BookingDetailsResponse,
  PaymentMethod
} from '../../core/models/booking.model';
import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { PaymentService } from '../../core/services/payment.service';

interface PaymentMethodOption {
  value: PaymentMethod;
  label: string;
  icon: string;
}

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './payment.component.html',
  styleUrl: './payment.component.css'
})
export class PaymentComponent implements OnInit {

  bookingId = '';
  booking: BookingDetailsResponse | null = null;

  selectedPaymentMethod: PaymentMethod = 'UPI';

  paymentMethods: PaymentMethodOption[] = [
    { value: 'UPI', label: 'UPI', icon: 'UPI' },
    { value: 'CARD', label: 'Card', icon: '💳' },
    { value: 'NET_BANKING', label: 'Net Banking', icon: '🏦' },
    { value: 'WALLET', label: 'Wallet', icon: '👛' }
  ];

  isLoading = true;
  isProcessing = false;
  isCancelling = false;
  errorMessage = '';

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
      this.router.navigate(['/bookings']);
      return;
    }

    this.loadBookingDetails();
  }

  loadBookingDetails(): void {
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

          if (this.booking.bookingStatus === 'CONFIRMED' || this.booking.payment?.paymentStatus === 'INITIATED') {
            this.router.navigate(['/booking-confirmation'], {
              queryParams: { bookingId: this.booking.bookingId },
              replaceUrl: true
            });
            return;
          }
        } else {
          this.errorMessage = response.message || 'Unable to load booking details.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Failed to load booking details. Please try again.';
        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadBookingDetails();
  }

  selectPaymentMethod(method: PaymentMethod): void {
    this.selectedPaymentMethod = method;
    this.errorMessage = '';
  }

  get canPay(): boolean {
    return !!this.booking && this.booking.bookingStatus === 'PENDING' && !this.booking.payment;
  }

  get canCancel(): boolean {
    return !!this.booking && this.booking.bookingStatus === 'PENDING';
  }

  payNow(): void {
    if (!this.booking || !this.canPay || this.isProcessing) {
      return;
    }

    this.isProcessing = true;
    this.errorMessage = '';

    this.paymentService.initiatePayment({
      bookingId: this.booking.bookingId,
      paymentMethod: this.selectedPaymentMethod
    }).subscribe({
      next: (response) => {
        this.isProcessing = false;

        if (response.success && response.data) {
          this.router.navigate(['/booking-confirmation'], {
            queryParams: {
              bookingId: this.booking!.bookingId
            }
          });
        } else {
          this.errorMessage = response.message || 'Unable to initiate payment.';
        }
      },
      error: (error) => {
        this.isProcessing = false;
        this.errorMessage =
          error.error?.message || 'Failed to initiate payment. Please try again.';
      }
    });
  }

  cancelBooking(): void {
    if (!this.booking || !this.canCancel || this.isCancelling) {
      return;
    }

    const currentUser = this.authService.getCurrentUser();
    if (!currentUser?.userId) {
      this.router.navigate(['/login']);
      return;
    }

    this.isCancelling = true;
    this.errorMessage = '';

    this.bookingService.cancelBooking(currentUser.userId, this.booking.bookingId).subscribe({
      next: (response) => {
        this.isCancelling = false;

        if (response.success) {
          this.router.navigate(['/booking-details', this.booking!.bookingId]);
        } else {
          this.errorMessage = response.message || 'Unable to cancel booking.';
        }
      },
      error: (error) => {
        this.isCancelling = false;
        this.errorMessage =
          error.error?.message || 'Failed to cancel booking. Please try again.';
      }
    });
  }

  get selectedSeatLabels(): string {
    if (!this.booking?.seats?.length) {
      return '—';
    }

    return this.booking.seats
      .map(seat => seat.seatNumber)
      .sort((a, b) => a.localeCompare(b, undefined, { numeric: true }))
      .join(', ');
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
}