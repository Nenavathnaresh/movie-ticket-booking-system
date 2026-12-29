import { AfterViewInit, Component, ElementRef, HostListener, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MovieResponse } from '../../core/models/movie.model';
import { TheatreResponse } from '../../core/models/theatre.model';
import { MoviesService } from '../../core/services/movies.service';
import { TheatreService } from '../../core/services/theatre.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {

  featuredMovies: MovieResponse[] = [];
  activeHeroIndex = 0;
  isHeroPaused = false;

  revealedSections = new Set<string>();

  private heroAutoSlideTimer?: ReturnType<typeof setInterval>;
  private readonly heroAutoSlideMs = 6000;
  private heroTouchStartX = 0;
  private revealObserver?: IntersectionObserver;

  // Now Showing movies
  movies: MovieResponse[] = [];

  // Coming Soon movies
  upcomingMovies: MovieResponse[] = [];

  // Genres used for filtering
  genres = [
    { name: 'All', icon: '🎬' },
    { name: 'Action', icon: '💥' },
    { name: 'Comedy', icon: '😂' },
    { name: 'Drama', icon: '🎭' },
    { name: 'Adventure', icon: '🗺️' },
    { name: 'Sci-Fi', icon: '🚀' },
    { name: 'Animation', icon: '✨' },
    { name: 'Crime', icon: '🕵️' }
  ];

  theatres: TheatreResponse[] = [];
  isLoadingTheatres = true;
  theatreErrorMessage = '';

  searchTerm = '';
  selectedGenre = 'All';
  isLoading = true;
  errorMessage = '';

  canScrollLeft = false;
  canScrollRight = false;
  canScrollUpcomingLeft = false;
  canScrollUpcomingRight = false;
  canScrollTheatresLeft = false;
  canScrollTheatresRight = false;

  private moviesRowElement?: HTMLElement;
  private upcomingRowElement?: HTMLElement;
  private theatresRowElement?: HTMLElement;

  @ViewChild('moviesRow')
  set moviesRowRef(ref: ElementRef<HTMLElement> | undefined) {
    this.moviesRowElement = ref?.nativeElement;
    if (this.moviesRowElement) {
      this.scheduleScrollCheck('movies');
    } else {
      this.canScrollLeft = false;
      this.canScrollRight = false;
    }
  }

  @ViewChild('upcomingRow')
  set upcomingRowRef(ref: ElementRef<HTMLElement> | undefined) {
    this.upcomingRowElement = ref?.nativeElement;
    if (this.upcomingRowElement) {
      this.scheduleScrollCheck('upcoming');
    } else {
      this.canScrollUpcomingLeft = false;
      this.canScrollUpcomingRight = false;
    }
  }

  @ViewChild('theatresRow')
  set theatresRowRef(ref: ElementRef<HTMLElement> | undefined) {
    this.theatresRowElement = ref?.nativeElement;
    if (this.theatresRowElement) {
      this.scheduleScrollCheck('theatres');
    } else {
      this.canScrollTheatresLeft = false;
      this.canScrollTheatresRight = false;
    }
  }

  private readonly fallbackPoster =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="600" viewBox="0 0 400 600">
        <rect width="400" height="600" fill="#161d31"/>
        <text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="22">No Poster</text>
        <text x="50%" y="54%" dominant-baseline="middle" text-anchor="middle" fill="#475569" font-family="Arial, sans-serif" font-size="14">Available</text>
      </svg>`
    );

  private readonly fallbackTheatreImage =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="450" viewBox="0 0 800 450">
        <rect width="800" height="450" fill="#161d31"/>
        <text x="50%" y="46%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="28">No Image</text>
        <text x="50%" y="56%" dominant-baseline="middle" text-anchor="middle" fill="#475569" font-family="Arial, sans-serif" font-size="18">Available</text>
      </svg>`
    );

  constructor(
    private movieSvc: MoviesService,
    private theatreSvc: TheatreService,
    private elementRef: ElementRef<HTMLElement>
  ) { }

  ngOnInit(): void {
    this.loadMovies();
    this.loadTheatres();
  }

  ngAfterViewInit(): void {
    this.setupScrollReveal();
  }

  isSectionRevealed(sectionKey: string): boolean {
    return this.revealedSections.has(sectionKey);
  }

  private setupScrollReveal(): void {
    const sections = this.elementRef.nativeElement.querySelectorAll<HTMLElement>('[data-reveal]');

    if (typeof IntersectionObserver === 'undefined') {
      sections.forEach(section => {
        const key = section.dataset['reveal'];
        if (key) {
          this.revealedSections.add(key);
        }
      });
      return;
    }

    this.revealObserver = new IntersectionObserver(
      entries => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            const key = (entry.target as HTMLElement).dataset['reveal'];
            if (key) {
              this.revealedSections.add(key);
            }
            this.revealObserver?.unobserve(entry.target);
          }
        }
      },
      {
        threshold: 0.12,
        rootMargin: '0px 0px -40px 0px'
      }
    );

    sections.forEach(section => this.revealObserver?.observe(section));
  }

  loadTheatres(): void {
    this.isLoadingTheatres = true;
    this.theatreErrorMessage = '';

    this.theatreSvc.getAllTheatres().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.theatres = response.data;
        } else {
          this.theatreErrorMessage =
            response.message || 'Unable to load theatres.';
        }

        this.isLoadingTheatres = false;
      },
      error: (error) => {
        this.theatreErrorMessage =
          error.error?.message || 'Failed to fetch theatres. Please try again later.';
        this.isLoadingTheatres = false;
      }
    });
  }

  retryTheatres(): void {
    this.loadTheatres();
  }

  getTheatreImageUrl(imageUrl: string | null | undefined): string {
    return imageUrl && imageUrl.trim() ? imageUrl : this.fallbackTheatreImage;
  }

  onTheatreImageError(event: Event): void {
    const image = event.target as HTMLImageElement;
    if (!image.src.startsWith('data:image/svg+xml')) {
      image.src = this.fallbackTheatreImage;
    }
  }

  formatScreens(screens: number): string {
    return screens === 1 ? '1 Screen' : `${screens} Screens`;
  }

  loadMovies(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.movieSvc.getAllMovies().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          const allMovies = response.data;
          this.movies = allMovies.filter(movie => movie.status === 'NOW_SHOWING');
          this.upcomingMovies = allMovies.filter(movie => movie.status === 'UPCOMING');

          const featured = allMovies.filter(movie => movie.featured);
          this.featuredMovies = featured.length > 0
            ? featured
            : (this.movies.length > 0 ? this.movies.slice(0, 3) : allMovies.slice(0, 3));
          this.activeHeroIndex = 0;
          this.startHeroAutoSlide();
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

  get filteredMovies(): MovieResponse[] {
    const search = this.searchTerm.trim().toLowerCase();

    return this.movies.filter(movie => {
      const genres = movie.genres ?? [];
      const matchesSearch =
        !search ||
        movie.title.toLowerCase().includes(search) ||
        genres.some(genre => genre.toLowerCase().includes(search)) ||
        (movie.language ?? '').toLowerCase().includes(search);

      const matchesGenre =
        this.selectedGenre === 'All' ||
        genres.some(genre => genre.toLowerCase() === this.selectedGenre.toLowerCase());

      return matchesSearch && matchesGenre;
    });
  }

  get featuredMovie(): MovieResponse | null {
    return this.featuredMovies[this.activeHeroIndex] ?? null;
  }

  getHeroBackdropStyle(movie: MovieResponse): string {
    const imageUrl = movie.backdropUrl || movie.posterUrl;
    const overlays = `linear-gradient(90deg, rgba(11, 16, 32, 0.98) 0%, rgba(11, 16, 32, 0.88) 38%, rgba(11, 16, 32, 0.38) 72%, rgba(11, 16, 32, 0.25) 100%), linear-gradient(0deg, var(--color-bg) 0%, transparent 40%)`;

    if (!imageUrl || !imageUrl.trim()) {
      return overlays;
    }

    return `${overlays}, url("${imageUrl}")`;
  }

  goToHeroSlide(index: number): void {
    if (this.featuredMovies.length <= 1 || index === this.activeHeroIndex) {
      return;
    }

    this.activeHeroIndex = (index + this.featuredMovies.length) % this.featuredMovies.length;
    this.restartHeroAutoSlide();
  }

  nextHeroSlide(): void {
    if (this.featuredMovies.length <= 1) {
      return;
    }

    this.activeHeroIndex = (this.activeHeroIndex + 1) % this.featuredMovies.length;
    this.restartHeroAutoSlide();
  }

  prevHeroSlide(): void {
    if (this.featuredMovies.length <= 1) {
      return;
    }

    this.activeHeroIndex =
      (this.activeHeroIndex - 1 + this.featuredMovies.length) % this.featuredMovies.length;
    this.restartHeroAutoSlide();
  }

  pauseHeroAutoSlide(): void {
    this.isHeroPaused = true;
    this.stopHeroAutoSlide();
  }

  resumeHeroAutoSlide(): void {
    this.isHeroPaused = false;
    this.startHeroAutoSlide();
  }

  onHeroTouchStart(event: TouchEvent): void {
    this.heroTouchStartX = event.changedTouches[0]?.clientX ?? 0;
  }

  onHeroTouchEnd(event: TouchEvent): void {
    const endX = event.changedTouches[0]?.clientX ?? 0;
    const deltaX = endX - this.heroTouchStartX;

    if (Math.abs(deltaX) < 45) {
      return;
    }

    if (deltaX < 0) {
      this.nextHeroSlide();
    } else {
      this.prevHeroSlide();
    }
  }

  private startHeroAutoSlide(): void {
    this.stopHeroAutoSlide();

    if (this.featuredMovies.length <= 1 || this.isHeroPaused) {
      return;
    }

    this.heroAutoSlideTimer = setInterval(() => {
      this.activeHeroIndex = (this.activeHeroIndex + 1) % this.featuredMovies.length;
    }, this.heroAutoSlideMs);
  }

  private restartHeroAutoSlide(): void {
    this.stopHeroAutoSlide();
    if (!this.isHeroPaused) {
      this.startHeroAutoSlide();
    }
  }

  private stopHeroAutoSlide(): void {
    if (this.heroAutoSlideTimer) {
      clearInterval(this.heroAutoSlideTimer);
      this.heroAutoSlideTimer = undefined;
    }
  }

  ngOnDestroy(): void {
    this.stopHeroAutoSlide();
    this.revealObserver?.disconnect();
  }

  formatGenres(genres: string[] | null | undefined): string {
    return (genres ?? []).join(', ');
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

  @HostListener('window:resize')
  onWindowResize(): void {
    this.updateScrollButtons('movies');
    this.updateScrollButtons('upcoming');
    this.updateScrollButtons('theatres');
  }

  scrollMovies(direction: 'left' | 'right'): void {
    this.scrollRow('movies', direction);
  }

  scrollUpcoming(direction: 'left' | 'right'): void {
    this.scrollRow('upcoming', direction);
  }

  scrollTheatres(direction: 'left' | 'right'): void {
    this.scrollRow('theatres', direction);
  }

  onMoviesScroll(): void {
    this.updateScrollButtons('movies');
  }

  onUpcomingScroll(): void {
    this.updateScrollButtons('upcoming');
  }

  onTheatresScroll(): void {
    this.updateScrollButtons('theatres');
  }

  private getRowElement(section: 'movies' | 'upcoming' | 'theatres'): HTMLElement | undefined {
    if (section === 'upcoming') {
      return this.upcomingRowElement;
    }
    if (section === 'theatres') {
      return this.theatresRowElement;
    }
    return this.moviesRowElement;
  }

  private scrollRow(section: 'movies' | 'upcoming' | 'theatres', direction: 'left' | 'right'): void {
    const row = this.getRowElement(section);
    if (!row) {
      return;
    }

    const scrollAmount = Math.max(row.clientWidth * 0.8, 260);
    row.scrollBy({
      left: direction === 'left' ? -scrollAmount : scrollAmount,
      behavior: 'smooth'
    });
  }

  updateScrollButtons(section: 'movies' | 'upcoming' | 'theatres' = 'movies'): void {
    const row = this.getRowElement(section);
    const canLeft = row ? row.scrollLeft > 4 : false;
    const canRight = row ? row.scrollWidth - row.clientWidth - row.scrollLeft > 4 : false;

    if (section === 'upcoming') {
      this.canScrollUpcomingLeft = canLeft;
      this.canScrollUpcomingRight = canRight;
    } else if (section === 'theatres') {
      this.canScrollTheatresLeft = canLeft;
      this.canScrollTheatresRight = canRight;
    } else {
      this.canScrollLeft = canLeft;
      this.canScrollRight = canRight;
    }
  }

  private resetScrollAndCheck(): void {
    requestAnimationFrame(() => {
      if (this.moviesRowElement) {
        this.moviesRowElement.scrollTo({ left: 0, behavior: 'auto' });
      }
      this.updateScrollButtons('movies');
    });
  }

  private scheduleScrollCheck(section: 'movies' | 'upcoming' | 'theatres' = 'movies'): void {
    requestAnimationFrame(() => this.updateScrollButtons(section));
  }

  selectGenre(genre: string): void {
    this.selectedGenre = genre;
    this.resetScrollAndCheck();
  }

  onSearchChange(): void {
    this.resetScrollAndCheck();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedGenre = 'All';
    this.resetScrollAndCheck();
  }

  bookMovie(movieId: string): void {
    console.log('Selected movie ID:', movieId);
  }
}