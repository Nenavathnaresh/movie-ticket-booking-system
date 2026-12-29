
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { TicketResponse } from '../../core/models/booking.model';

@Component({
  selector: 'app-ticket-details',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './ticket-details.component.html',
  styleUrl: './ticket-details.component.css'
})
export class TicketDetailsComponent implements OnInit {

  ticket: TicketResponse | null = null;

  isLoading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private authService: AuthService,
    private bookingService: BookingService
  ) { }

  ngOnInit(): void {
    this.loadTicket();
  }

  loadTicket(): void {
    const bookingId = this.route.snapshot.paramMap.get('bookingId');

    if (!bookingId) {
      this.errorMessage = 'Invalid booking ID.';
      this.isLoading = false;
      return;
    }

    if (!this.authService.isLoggedIn()) {
      this.errorMessage = 'Please log in to view your ticket.';
      this.isLoading = false;
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.bookingService.getTicketByBookingId(bookingId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.ticket = response.data;
        } else {
          this.errorMessage =
            response.message || 'Unable to load ticket details.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message ||
          'Something went wrong while loading your ticket.';

        this.isLoading = false;
      }
    });
  }

  formatDate(date: string | null | undefined): string {
    if (!date) {
      return 'Not available';
    }

    return new Date(date).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'long',
      year: 'numeric'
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

  formatDateTime(date: string | null | undefined): string {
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

  formatAmount(amount: number | null | undefined): string {
    return (amount ?? 0).toLocaleString('en-IN', {
      style: 'currency',
      currency: 'INR'
    });
  }

  printTicket(): void {
    window.print();
  }

  retry(): void {
    this.loadTicket();
  }
}
