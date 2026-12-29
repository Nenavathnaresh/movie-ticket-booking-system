
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, DatePipe, CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';

import { BookingService } from '../../../core/services/booking.service';
import { AuthService } from '../../../core/services/auth.service';

import {
  BookingResponse,
  BookingStatus,
  BookingHistoryParams
} from '../../../core/models/booking.model';

@Component({
  selector: 'app-bookings',
  standalone: true,
  imports: [
    CommonModule,
    DatePipe,
    CurrencyPipe,
    RouterLink,
    LucideAngularModule
  ],
  templateUrl: './bookings.component.html',
  styleUrl: './bookings.component.css'
})
export class BookingsComponent implements OnInit {

  private readonly bookingService = inject(BookingService);
  private readonly authService = inject(AuthService);

  bookings: BookingResponse[] = [];

  loading = false;
  errorMessage = '';

  // Filter state
  selectedStatus = 'ALL';
  fromDate = '';
  toDate = '';
  sortDirection: 'DESC' | 'ASC' = 'DESC';

  // Pagination state
  currentPage = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  isFirstPage = true;
  isLastPage = true;

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(page: number = this.currentPage): void {

    const user = this.authService.getCurrentUser();

    if (!user?.userId) {
      this.errorMessage =
        'Unable to identify your account. Please log in again.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const filters: BookingHistoryParams = {
      page,
      size: this.pageSize,
      sortBy: 'BOOKING_TIME',
      direction: this.sortDirection
    };

    if (this.selectedStatus !== 'ALL') {
      filters.status = this.selectedStatus as BookingStatus;
    }

    if (this.fromDate) {
      filters.fromDate = this.fromDate;
    }

    if (this.toDate) {
      filters.toDate = this.toDate;
    }

    this.bookingService
      .getBookingHistory(user.userId, filters)
      .subscribe({
        next: (response) => {

          if (response.success && response.data) {
            const pageData = response.data;

            this.bookings = pageData.content;
            this.currentPage = pageData.currentPage;
            this.totalElements = pageData.totalElements;
            this.totalPages = pageData.totalPages;
            this.isFirstPage = pageData.first;
            this.isLastPage = pageData.last;
          } else {
            this.errorMessage =
              response.message || 'Unable to load bookings.';
          }

          this.loading = false;
        },
        error: (error) => {
          this.errorMessage =
            error.error?.message ||
            'Something went wrong while loading your bookings.';

          this.loading = false;
        }
      });
  }

  applyFilters(): void {
    if (this.fromDate && this.toDate && this.fromDate > this.toDate) {
      this.errorMessage = 'From date cannot be later than to date.';
      return;
    }

    this.currentPage = 0;
    this.loadBookings(0);
  }

  onStatusChange(status: string): void {
    this.selectedStatus = status;
    this.applyFilters();
  }

  onSortChange(direction: string): void {
    this.sortDirection = direction as 'ASC' | 'DESC';
    this.currentPage = 0;
    this.loadBookings(0);
  }

  clearFilters(): void {
    this.selectedStatus = 'ALL';
    this.fromDate = '';
    this.toDate = '';
    this.sortDirection = 'DESC';
    this.currentPage = 0;

    this.loadBookings(0);
  }

  goToPage(page: number): void {
    if (
      page < 0 ||
      page >= this.totalPages ||
      page === this.currentPage ||
      this.loading
    ) {
      return;
    }

    this.loadBookings(page);
  }

  get pageNumbers(): number[] {
    const start = Math.max(0, this.currentPage - 2);
    const end = Math.min(this.totalPages, start + 5);
    const adjustedStart = Math.max(0, end - 5);

    return Array.from(
      { length: end - adjustedStart },
      (_, index) => adjustedStart + index
    );
  }

  getStatusClass(status: BookingStatus): string {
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

  get hasActiveFilters(): boolean {
    return this.selectedStatus !== 'ALL' || !!this.fromDate || !!this.toDate;
  }

  getSeatLabel(seats: string[]): string {
    return seats?.length ? seats.join(', ') : 'Not available';
  }

  retry(): void {
    this.loadBookings();
  }
}
