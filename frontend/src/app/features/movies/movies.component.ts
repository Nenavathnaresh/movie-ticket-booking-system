import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { MovieResponse } from '../../core/models/movie.model';
import { MoviesService } from '../../core/services/movies.service';

@Component({
  selector: 'app-movies',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './movies.component.html',
  styleUrl: './movies.component.css'
})
export class MoviesComponent implements OnInit, OnDestroy {

  private queryParamsSubscription?: Subscription;

  searchTerm = '';
  selectedGenre = 'All';
  selectedLanguage = 'All';
  minimumRating = 0;
  sortBy = 'featured';

  currentPage = 1;
  pageSize = 8;
  isMobileFiltersOpen = false;

  genres: string[] = ['All'];
  languages: string[] = ['All'];

  movies: MovieResponse[] = [];
  isLoading = true;
  errorMessage = '';

  private readonly fallbackPoster =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="600" viewBox="0 0 400 600">
        <rect width="400" height="600" fill="#161d31"/>
        <text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="22">No Poster</text>
        <text x="50%" y="54%" dominant-baseline="middle" text-anchor="middle" fill="#475569" font-family="Arial, sans-serif" font-size="14">Available</text>
      </svg>`
    );

  constructor(
    private route: ActivatedRoute,
    private movieSvc: MoviesService
  ) { }

  ngOnInit(): void {
    // Read search terms passed from the header or homepage.
    this.queryParamsSubscription = this.route.queryParams.subscribe(params => {
      this.searchTerm = params['search'] ?? '';
      this.currentPage = 1;
    });

    this.loadMovies();
  }

  loadMovies(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.movieSvc.getAllMovies().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.movies = response.data.filter(movie => movie.status != 'UPCOMING');
          this.updateFilterOptions();
        } else {
          this.errorMessage =
            response.message || 'Unable to load movies.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Failed to fetch movies. Please try again later.';
        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadMovies();
  }

  private updateFilterOptions(): void {
    const genreSet = new Set<string>();
    const languageSet = new Set<string>();

    for (const movie of this.movies) {
      (movie.genres ?? []).forEach(genre => {
        if (genre && genre.trim()) {
          genreSet.add(genre.trim());
        }
      });

      if (movie.language && movie.language.trim()) {
        languageSet.add(movie.language.trim());
      }
    }

    this.genres = ['All', ...Array.from(genreSet).sort((a, b) => a.localeCompare(b))];
    this.languages = ['All', ...Array.from(languageSet).sort((a, b) => a.localeCompare(b))];
  }

  get filteredMovies(): MovieResponse[] {
    const search = this.searchTerm.trim().toLowerCase();

    let result = this.movies.filter(movie => {
      const genres = movie.genres ?? [];
      const rating = movie.rating ?? 0;

      const matchesSearch =
        !search ||
        movie.title.toLowerCase().includes(search) ||
        genres.some(genre => genre.toLowerCase().includes(search)) ||
        (movie.language ?? '').toLowerCase().includes(search);

      const matchesGenre =
        this.selectedGenre === 'All' ||
        genres.some(genre => genre.toLowerCase() === this.selectedGenre.toLowerCase());

      const matchesLanguage =
        this.selectedLanguage === 'All' ||
        (movie.language ?? '').toLowerCase() === this.selectedLanguage.toLowerCase();

      const matchesRating = rating >= this.minimumRating;

      return matchesSearch &&
        matchesGenre &&
        matchesLanguage &&
        matchesRating;
    });

    switch (this.sortBy) {
      case 'rating':
        result = [...result].sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0));
        break;

      case 'title':
        result = [...result].sort((a, b) =>
          a.title.localeCompare(b.title)
        );
        break;

      case 'newest':
        result = [...result].sort(
          (a, b) => (b.releaseYear ?? 0) - (a.releaseYear ?? 0)
        );
        break;

      default:
        result = [...result].sort((a, b) => {
          const featuredDiff = Number(b.featured) - Number(a.featured);
          return featuredDiff !== 0 ? featuredDiff : (b.rating ?? 0) - (a.rating ?? 0);
        });
    }

    return result;
  }

  get totalPages(): number {
    return Math.ceil(this.filteredMovies.length / this.pageSize);
  }

  get paginatedMovies(): MovieResponse[] {
    const startIndex = (this.currentPage - 1) * this.pageSize;

    return this.filteredMovies.slice(
      startIndex,
      startIndex + this.pageSize
    );
  }

  get pageNumbers(): number[] {
    return Array.from(
      { length: this.totalPages },
      (_, index) => index + 1
    );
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

  get activeFilterCount(): number {
    let count = 0;
    if (this.selectedGenre !== 'All') count += 1;
    if (this.selectedLanguage !== 'All') count += 1;
    if (this.minimumRating > 0) count += 1;
    return count;
  }

  toggleMobileFilters(): void {
    this.isMobileFiltersOpen = !this.isMobileFiltersOpen;
  }

  onFilterChange(): void {
    this.currentPage = 1;
  }

  changePage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      const listing = document.getElementById('movies-listing');
      listing?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedGenre = 'All';
    this.selectedLanguage = 'All';
    this.minimumRating = 0;
    this.sortBy = 'featured';
    this.currentPage = 1;
  }

  ngOnDestroy(): void {
    this.queryParamsSubscription?.unsubscribe();
  }
}