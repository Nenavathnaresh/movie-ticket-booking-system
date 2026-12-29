import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { CastMember, MovieResponse } from '../../core/models/movie.model';
import { ShowResponse } from '../../core/models/show.model';
import { MoviesService } from '../../core/services/movies.service';
import { ShowService } from '../../core/services/show.service';

interface ShowDateOption {
  value: string;
  day: string;
  date: string;
  month: string;
}

interface TheatreShowGroup {
  theatreId: string;
  theatreName: string;
  city: string;
  formats: string[];
  shows: ShowResponse[];
}

@Component({
  selector: 'app-movie-details',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './movie-details.component.html',
  styleUrl: './movie-details.component.css'
})
export class MovieDetailsComponent implements OnInit, OnDestroy {

  private routeSubscription?: Subscription;
  private currentMovieId: string | null = null;

  movie: MovieResponse | null = null;
  castList: CastMember[] = [];

  isLoading = true;
  errorMessage = '';

  selectedDate = '';
  selectedTheatreId = '';
  selectedShow: ShowResponse | null = null;
  bookingMessage = '';

  allShows: ShowResponse[] = [];
  dates: ShowDateOption[] = [];
  theatres: TheatreShowGroup[] = [];
  isLoadingShows = false;
  showsErrorMessage = '';

  private readonly fallbackPoster =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="600" viewBox="0 0 400 600">
        <rect width="400" height="600" fill="#161d31"/>
        <text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="22">No Poster</text>
        <text x="50%" y="54%" dominant-baseline="middle" text-anchor="middle" fill="#475569" font-family="Arial, sans-serif" font-size="14">Available</text>
      </svg>`
    );

  private readonly fallbackCastImage =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="120" height="120" viewBox="0 0 120 120">
        <rect width="120" height="120" fill="#1e293b"/>
        <circle cx="60" cy="46" r="20" fill="#475569"/>
        <path d="M24 108c4-22 20-34 36-34s32 12 36 34" fill="#475569"/>
      </svg>`
    );

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private moviesService: MoviesService,
    private showService: ShowService
  ) { }

  ngOnInit(): void {
    this.routeSubscription = this.route.paramMap.subscribe(params => {
      const movieId = params.get('id');
      this.currentMovieId = movieId;
      this.loadMovie(movieId);
    });
  }

  loadMovie(movieId: string | null): void {
    if (!movieId) {
      this.movie = null;
      this.castList = [];
      this.errorMessage = '';
      this.isLoading = false;
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.movie = null;
    this.castList = [];
    this.resetShowsState();

    this.moviesService.getMovieById(movieId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.movie = response.data;
          this.castList = this.prepareCastList(response.data.cast);
          this.loadShows(response.data.id);
        } else {
          this.errorMessage = response.message || 'Unable to load movie details.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        if (error.status === 404) {
          this.movie = null;
          this.errorMessage = '';
        } else {
          this.errorMessage =
            error.error?.message || 'Failed to fetch movie details. Please try again later.';
        }

        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadMovie(this.currentMovieId);
  }

  loadShows(movieId: string): void {
    this.isLoadingShows = true;
    this.showsErrorMessage = '';

    this.showService.getShows().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.allShows = response.data
            .filter(show => show.movieId === movieId)
            .sort((a, b) => a.startTime.localeCompare(b.startTime));

          this.buildDateOptions();
          if (this.dates.length > 0) {
            this.selectedDate = this.dates[0].value;
            this.buildTheatreGroups();
          }
        } else {
          this.showsErrorMessage = response.message || 'Unable to load shows.';
        }

        this.isLoadingShows = false;
      },
      error: (error) => {
        this.showsErrorMessage =
          error.error?.message || 'Failed to fetch shows. Please try again later.';
        this.isLoadingShows = false;
      }
    });
  }

  retryShows(): void {
    if (this.movie) {
      this.loadShows(this.movie.id);
    }
  }

  private resetShowsState(): void {
    this.allShows = [];
    this.dates = [];
    this.theatres = [];
    this.selectedDate = '';
    this.selectedTheatreId = '';
    this.selectedShow = null;
    this.showsErrorMessage = '';
    this.isLoadingShows = false;
    this.bookingMessage = '';
  }

  private buildDateOptions(): void {
    const uniqueDates = Array.from(
      new Set(this.allShows.map(show => show.startTime.slice(0, 10)))
    ).sort();

    this.dates = uniqueDates.map(dateValue => {
      const parsed = new Date(`${dateValue}T00:00:00`);
      return {
        value: dateValue,
        day: parsed.toLocaleDateString('en-IN', { weekday: 'short' }).toUpperCase(),
        date: parsed.toLocaleDateString('en-IN', { day: '2-digit' }),
        month: parsed.toLocaleDateString('en-IN', { month: 'short' }).toUpperCase()
      };
    });
  }

  private buildTheatreGroups(): void {
    const showsForDate = this.allShows.filter(
      show => show.startTime.slice(0, 10) === this.selectedDate
    );

    const groupMap = new Map<string, TheatreShowGroup>();

    for (const show of showsForDate) {
      const existing = groupMap.get(show.theatreId);
      const formattedType = this.formatScreenType(show.screenType);

      if (existing) {
        existing.shows.push(show);
        if (!existing.formats.includes(formattedType)) {
          existing.formats.push(formattedType);
        }
      } else {
        groupMap.set(show.theatreId, {
          theatreId: show.theatreId,
          theatreName: show.theatreName,
          city: show.city,
          formats: [formattedType],
          shows: [show]
        });
      }
    }

    this.theatres = Array.from(groupMap.values());
    this.selectedTheatreId = this.theatres[0]?.theatreId ?? '';
    this.selectedShow = null;
  }

  formatScreenType(screenType: string | null | undefined): string {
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

  formatShowTime(dateTime: string): string {
    const parsed = new Date(dateTime);
    if (Number.isNaN(parsed.getTime())) {
      return dateTime;
    }

    return parsed.toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  private prepareCastList(cast: CastMember[] | null | undefined): CastMember[] {
    if (!cast || cast.length === 0) {
      return [];
    }

    const seen = new Set<string>();
    const unique: CastMember[] = [];

    for (const member of cast) {
      const key = `${(member.name ?? '').trim().toLowerCase()}|${(member.role ?? '').trim().toLowerCase()}`;
      if (!seen.has(key)) {
        seen.add(key);
        unique.push(member);
      }
    }

    return unique.sort((a, b) => (a.displayOrder ?? 0) - (b.displayOrder ?? 0));
  }

  get selectedTheatre(): TheatreShowGroup | undefined {
    return this.theatres.find(
      theatre => theatre.theatreId === this.selectedTheatreId
    );
  }

  get statusLabel(): string {
    return this.movie?.status === 'UPCOMING' ? 'COMING SOON' : 'NOW SHOWING';
  }

  formatDuration(minutes: number | null | undefined): string {
    if (!minutes || minutes <= 0) {
      return '';
    }

    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;

    return hours > 0 ? `${hours}h ${remainingMinutes}m` : `${remainingMinutes}m`;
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

  getCastImageUrl(imageUrl: string | null | undefined): string {
    if (!imageUrl || !imageUrl.trim() || imageUrl.includes('placeholder.jpg')) {
      return this.fallbackCastImage;
    }

    return imageUrl;
  }

  onCastImageError(event: Event): void {
    const image = event.target as HTMLImageElement;
    if (!image.src.startsWith('data:image/svg+xml')) {
      image.src = this.fallbackCastImage;
    }
  }

  scrollToShowSelection(): void {
    const showSelection = document.getElementById('show-selection');
    showSelection?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  selectDate(date: string): void {
    this.selectedDate = date;
    this.buildTheatreGroups();
    this.bookingMessage = '';
  }

  selectTheatre(theatreId: string): void {
    this.selectedTheatreId = theatreId;
    this.selectedShow = null;
    this.bookingMessage = '';
  }

  selectShow(show: ShowResponse): void {
    this.selectedShow = show;
    this.bookingMessage = '';
  }

  bookTickets(): void {
    if (!this.movie || !this.selectedShow || !this.selectedTheatre) {
      return;
    }

    this.router.navigate(['/seat-selection'], {
      queryParams: {
        showId: this.selectedShow.showId,
        movieId: this.movie.id,
        movieTitle: this.movie.title,
        poster: this.movie.posterUrl ?? '',
        theatreId: this.selectedShow.theatreId,
        theatreName: this.selectedShow.theatreName,
        location: this.selectedShow.city,
        screenName: this.selectedShow.screenName,
        screenType: this.formatScreenType(this.selectedShow.screenType),
        date: this.selectedDate,
        showtime: this.formatShowTime(this.selectedShow.startTime)
      }
    });
  }

  get backdropStyle(): string {
    const overlays = `
      linear-gradient(
        90deg,
        #0B1020 10%,
        rgba(11,16,32,0.88) 45%,
        rgba(11,16,32,0.35) 100%
      ),
      linear-gradient(
        0deg,
        #0B1020 0%,
        transparent 60%
      )
    `;

    const imageUrl =
      this.movie?.backdropUrl && !this.movie.backdropUrl.includes('placeholder.jpg')
        ? this.movie.backdropUrl
        : this.movie?.posterUrl;

    if (!imageUrl || !imageUrl.trim()) {
      return overlays;
    }

    return `${overlays}, url("${imageUrl}")`;
  }

  ngOnDestroy(): void {
    this.routeSubscription?.unsubscribe();
  }
}