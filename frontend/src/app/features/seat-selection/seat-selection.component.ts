import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ShowSeatResponse } from '../../core/models/seat.model';
import { AuthService } from '../../core/services/auth.service';
import { BookingService } from '../../core/services/booking.service';
import { SeatService } from '../../core/services/seat.service';
import { ShowService } from '../../core/services/show.service';

interface SeatRow {
  label: string;
  seats: ShowSeatResponse[];
}

interface SeatCategorySummary {
  type: string;
  label: string;
  price: number;
  selectedCount: number;
}

@Component({
  selector: 'app-seat-selection',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './seat-selection.component.html',
  styleUrl: './seat-selection.component.css'
})
export class SeatSelectionComponent implements OnInit {

  showId = '';
  movieId = '';
  movieTitle = '';
  poster = '';

  theatreId = '';
  theatreName = '';
  location = '';
  screenName = '';
  screenType = '';

  date = '';
  showtime = '';

  selectedShowSeatIds: string[] = [];
  maxSeats = 8;

  seats: ShowSeatResponse[] = [];
  seatRows: SeatRow[] = [];

  isLoading = true;
  isCreatingBooking = false;
  errorMessage = '';
  loadErrorMessage = '';
  successMessage = '';

  private readonly fallbackPoster =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="200" height="300" viewBox="0 0 200 300">
        <rect width="200" height="300" fill="#161d31"/>
        <text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="14">No Poster</text>
      </svg>`
    );

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private bookingService: BookingService,
    private seatService: SeatService,
    private showService: ShowService
  ) { }

  ngOnInit(): void {
    const params = this.route.snapshot.queryParams;

    this.showId = params['showId'] ?? '';
    this.movieId = params['movieId'] ?? '';
    this.movieTitle = params['movieTitle'] ?? '';
    this.poster = params['poster'] ?? '';

    this.theatreId = params['theatreId'] ?? '';
    this.theatreName = params['theatreName'] ?? '';
    this.location = params['location'] ?? '';
    this.screenName = params['screenName'] ?? '';
    this.screenType = params['screenType'] ?? '';

    this.date = params['date'] ?? '';
    this.showtime = params['showtime'] ?? '';

    if (!this.showId) {
      this.router.navigate(['/movies']);
      return;
    }

    if (!this.movieTitle || !this.theatreName || !this.date || !this.showtime) {
      this.loadShowInfo();
    }

    this.loadShowSeats();
  }

  private loadShowInfo(): void {
    this.showService.getShowById(this.showId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          const show = response.data;
          this.movieId = this.movieId || show.movieId;
          this.movieTitle = this.movieTitle || show.movieTitle;
          this.theatreId = this.theatreId || show.theatreId;
          this.theatreName = this.theatreName || show.theatreName;
          this.location = this.location || show.city;
          this.screenName = this.screenName || show.screenName;
          this.screenType = this.screenType || this.formatScreenType(show.screenType);
          this.date = this.date || show.startTime.slice(0, 10);
          this.showtime = this.showtime || this.formatShowTime(show.startTime);
        }
      }
    });
  }

  loadShowSeats(): void {
    this.isLoading = true;
    this.loadErrorMessage = '';
    this.errorMessage = '';

    this.seatService.getShowSeats(this.showId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.seats = response.data;
          this.seatRows = this.groupSeatsByRow(this.seats);
        } else {
          this.loadErrorMessage = response.message || 'Unable to load seats for this show.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.loadErrorMessage =
          error.error?.message || 'Failed to load seats. Please try again later.';
        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadShowSeats();
  }

  private groupSeatsByRow(seats: ShowSeatResponse[]): SeatRow[] {
    const rowMap = new Map<string, ShowSeatResponse[]>();

    for (const seat of seats) {
      const rowLabel = (seat.row || seat.seatNumber.replace(/\d+/g, '') || '?').toUpperCase();
      const existing = rowMap.get(rowLabel);
      if (existing) {
        existing.push(seat);
      } else {
        rowMap.set(rowLabel, [seat]);
      }
    }

    return Array.from(rowMap.entries())
      .sort(([rowA], [rowB]) => rowA.localeCompare(rowB))
      .map(([label, rowSeats]) => ({
        label,
        seats: [...rowSeats].sort((a, b) => this.getSeatSortNumber(a.seatNumber) - this.getSeatSortNumber(b.seatNumber))
      }));
  }

  private getSeatSortNumber(seatNumber: string): number {
    const numeric = seatNumber.match(/\d+/);
    return numeric ? Number(numeric[0]) : 0;
  }

  getSeatDisplayNumber(seat: ShowSeatResponse): string {
    const numeric = seat.seatNumber.match(/\d+/);
    return numeric ? numeric[0] : seat.seatNumber;
  }

  getSeatTypeClass(seatType: string): string {
    const normalized = (seatType ?? '').toUpperCase();
    if (normalized === 'RECLINER') {
      return 'recliner';
    }
    if (normalized === 'PREMIUM' || normalized === 'GOLD') {
      return 'gold';
    }
    return 'silver';
  }

  formatSeatType(seatType: string): string {
    if (!seatType) {
      return 'Standard';
    }
    return seatType
      .toLowerCase()
      .replace(/_/g, ' ')
      .replace(/\b\w/g, char => char.toUpperCase());
  }

  private formatScreenType(screenType: string | null | undefined): string {
    switch (screenType) {
      case 'TWO_D':
        return '2D';
      case 'THREE_D':
        return '3D';
      case 'FOUR_DX':
        return '4DX';
      default:
        return (screenType ?? '').replace(/_/g, ' ');
    }
  }

  private formatShowTime(dateTime: string): string {
    const parsed = new Date(dateTime);
    if (Number.isNaN(parsed.getTime())) {
      return dateTime;
    }

    return parsed.toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  getPosterUrl(posterUrl: string | null | undefined): string {
    return posterUrl && posterUrl.trim() ? posterUrl : this.fallbackPoster;
  }

  onPosterError(event: Event): void {
    const image = event.target as HTMLImageElement;
    if (!image.src.startsWith('data:image/svg+xml')) {
      image.src = this.fallbackPoster;
    }
  }

  isAvailable(seat: ShowSeatResponse): boolean {
    return seat.status === 'AVAILABLE';
  }

  isSelected(showSeatId: string): boolean {
    return this.selectedShowSeatIds.includes(showSeatId);
  }

  toggleSeat(seat: ShowSeatResponse): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.isAvailable(seat)) {
      return;
    }

    if (this.isSelected(seat.showSeatId)) {
      this.selectedShowSeatIds = this.selectedShowSeatIds.filter(
        id => id !== seat.showSeatId
      );
      return;
    }

    if (this.selectedShowSeatIds.length >= this.maxSeats) {
      this.errorMessage = `You can select a maximum of ${this.maxSeats} seats.`;
      return;
    }

    this.selectedShowSeatIds = [...this.selectedShowSeatIds, seat.showSeatId];
  }

  get selectedSeatDetails(): ShowSeatResponse[] {
    return this.seats.filter(
      seat => this.selectedShowSeatIds.includes(seat.showSeatId)
    );
  }

  get totalAmount(): number {
    return this.selectedSeatDetails.reduce(
      (total, seat) => total + seat.price,
      0
    );
  }

  get selectedSeatLabels(): string {
    return this.selectedSeatDetails
      .map(seat => seat.seatNumber)
      .sort((a, b) => a.localeCompare(b, undefined, { numeric: true }))
      .join(', ');
  }

  get seatCategories(): SeatCategorySummary[] {
    const categoryMap = new Map<string, SeatCategorySummary>();

    for (const seat of this.seats) {
      const key = (seat.seatType ?? 'REGULAR').toUpperCase();
      const existing = categoryMap.get(key);
      const isSeatSelected = this.isSelected(seat.showSeatId);

      if (existing) {
        if (isSeatSelected) {
          existing.selectedCount += 1;
        }
      } else {
        categoryMap.set(key, {
          type: key,
          label: this.formatSeatType(key),
          price: seat.price,
          selectedCount: isSeatSelected ? 1 : 0
        });
      }
    }

    return Array.from(categoryMap.values()).sort((a, b) => a.price - b.price);
  }

  clearSelection(): void {
    this.selectedShowSeatIds = [];
    this.errorMessage = '';
    this.successMessage = '';
  }

  continueToPayment(): void {
    if (this.selectedShowSeatIds.length === 0) {
      this.errorMessage = 'Please select at least one seat.';
      return;
    }

    const currentUser = this.authService.getCurrentUser();
    if (!currentUser?.userId) {
      this.router.navigate(['/login']);
      return;
    }

    if (this.isCreatingBooking) {
      return;
    }

    this.isCreatingBooking = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.bookingService.createBooking({
      userId: currentUser.userId,
      showId: this.showId,
      showSeatIds: this.selectedShowSeatIds
    }).subscribe({
      next: (response) => {
        this.isCreatingBooking = false;

        if (response.success && response.data) {
          this.router.navigate(['/payment'], {
            queryParams: {
              bookingId: response.data.bookingId
            }
          });
        } else {
          this.errorMessage =
            response.message || 'Unable to create booking. Please try again.';
        }
      },
      error: (error) => {
        this.isCreatingBooking = false;
        this.errorMessage =
          error.error?.message ||
          'Unable to reserve selected seats. They may already be booked.';
        this.selectedShowSeatIds = [];
        this.loadShowSeats();
      }
    });
  }
}