import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { ScreenResponse } from '../../core/models/screen.model';
import { TheatreResponse } from '../../core/models/theatre.model';
import { ScreenService } from '../../core/services/screen.service';
import { TheatreService } from '../../core/services/theatre.service';

@Component({
  selector: 'app-theatres',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './theatres.component.html',
  styleUrl: './theatres.component.css'
})
export class TheatresComponent implements OnInit, OnDestroy {

  private queryParamsSubscription?: Subscription;

  theatres: TheatreResponse[] = [];
  cities: string[] = ['All'];

  searchTerm = '';
  selectedCity = 'All';
  selectedTheatreId: string | null = null;

  isLoading = true;
  errorMessage = '';

  expandedTheatreIds = new Set<string>();
  screensByTheatre: Record<string, ScreenResponse[]> = {};
  loadingScreens: Record<string, boolean> = {};
  screenErrors: Record<string, string> = {};

  private readonly fallbackImage =
    'data:image/svg+xml;charset=UTF-8,' +
    encodeURIComponent(
      `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="450" viewBox="0 0 800 450">
        <rect width="800" height="450" fill="#161d31"/>
        <text x="50%" y="46%" dominant-baseline="middle" text-anchor="middle" fill="#64748b" font-family="Arial, sans-serif" font-size="28">No Image</text>
        <text x="50%" y="56%" dominant-baseline="middle" text-anchor="middle" fill="#475569" font-family="Arial, sans-serif" font-size="18">Available</text>
      </svg>`
    );

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private theatreService: TheatreService,
    private screenService: ScreenService
  ) { }

  ngOnInit(): void {
    this.queryParamsSubscription = this.route.queryParams.subscribe(params => {
      this.selectedTheatreId = params['theatreId'] ?? null;
      if (this.theatres.length > 0 && this.selectedTheatreId) {
        this.scrollToSelectedTheatre();
      }
    });

    this.loadTheatres();
  }

  loadTheatres(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.theatreService.getAllTheatres().subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.theatres = response.data;
          this.updateCityFilters();

          if (this.selectedTheatreId) {
            this.scrollToSelectedTheatre();
          }
        } else {
          this.errorMessage = response.message || 'Unable to load theatres.';
        }

        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Failed to fetch theatres. Please try again later.';
        this.isLoading = false;
      }
    });
  }

  retry(): void {
    this.loadTheatres();
  }

  private updateCityFilters(): void {
    const citySet = new Set<string>();
    for (const theatre of this.theatres) {
      if (theatre.city && theatre.city.trim()) {
        citySet.add(theatre.city.trim());
      }
    }

    this.cities = ['All', ...Array.from(citySet).sort((a, b) => a.localeCompare(b))];
  }

  get filteredTheatres(): TheatreResponse[] {
    const search = this.searchTerm.trim().toLowerCase();

    return this.theatres.filter(theatre => {
      const matchesSearch =
        !search ||
        theatre.name.toLowerCase().includes(search) ||
        (theatre.city ?? '').toLowerCase().includes(search) ||
        (theatre.address ?? '').toLowerCase().includes(search);

      const matchesCity =
        this.selectedCity === 'All' ||
        (theatre.city ?? '').toLowerCase() === this.selectedCity.toLowerCase();

      return matchesSearch && matchesCity;
    });
  }

  getImageUrl(imageUrl: string | null | undefined): string {
    return imageUrl && imageUrl.trim() ? imageUrl : this.fallbackImage;
  }

  onImageError(event: Event): void {
    const image = event.target as HTMLImageElement;
    if (!image.src.startsWith('data:image/svg+xml')) {
      image.src = this.fallbackImage;
    }
  }

  formatScreens(screens: number): string {
    return screens === 1 ? '1 Screen' : `${screens} Screens`;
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

  isTheatreExpanded(theatreId: string): boolean {
    return this.expandedTheatreIds.has(theatreId);
  }

  toggleScreens(theatreId: string): void {
    if (this.expandedTheatreIds.has(theatreId)) {
      this.expandedTheatreIds.delete(theatreId);
      return;
    }

    this.expandedTheatreIds.add(theatreId);

    if (!this.screensByTheatre[theatreId] && !this.loadingScreens[theatreId]) {
      this.loadScreensForTheatre(theatreId);
    }
  }

  loadScreensForTheatre(theatreId: string): void {
    this.loadingScreens[theatreId] = true;
    this.screenErrors[theatreId] = '';

    this.screenService.getScreensByTheatre(theatreId).subscribe({
      next: (response) => {
        if (response.success && response.data) {
          this.screensByTheatre[theatreId] = [...response.data].sort(
            (a, b) => (a.displayOrder ?? 0) - (b.displayOrder ?? 0)
          );
        } else {
          this.screenErrors[theatreId] = response.message || 'Unable to load screens.';
        }

        this.loadingScreens[theatreId] = false;
      },
      error: (error) => {
        this.screenErrors[theatreId] =
          error.error?.message || 'Failed to load screens.';
        this.loadingScreens[theatreId] = false;
      }
    });
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedCity = 'All';
    this.clearSelection();
  }

  clearSelection(): void {
    if (!this.selectedTheatreId) {
      return;
    }

    this.selectedTheatreId = null;
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { theatreId: null },
      queryParamsHandling: 'merge'
    });
  }

  private scrollToSelectedTheatre(): void {
    requestAnimationFrame(() => {
      const el = document.getElementById(`theatre-${this.selectedTheatreId}`);
      el?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    });
  }

  ngOnDestroy(): void {
    this.queryParamsSubscription?.unsubscribe();
  }
}
