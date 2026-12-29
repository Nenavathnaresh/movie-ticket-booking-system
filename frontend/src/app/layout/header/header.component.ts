import { Component, ElementRef, HostListener } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { LucideAngularModule } from 'lucide-angular';
import { AuthModalService } from '../../core/services/auth-modal.service';
import { AuthService } from '../../core/services/auth.service';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    FormsModule,
    AsyncPipe,
    RouterLink,
    RouterLinkActive,
    LucideAngularModule
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent {

  searchTerm = '';
  selectedCity = 'Hyderabad';
  isLocationOpen = false;
  isUserMenuOpen = false;
  isScrolled = false;

  cities = [
    'Hyderabad',
    'Bengaluru',
    'Mumbai',
    'Delhi',
    'Chennai',
    'Pune'
  ];
  currentUser$ = this.authService.currentUser$;

  constructor(
    private router: Router,
    private authService: AuthService,
    private authModalService: AuthModalService,
    private elementRef: ElementRef<HTMLElement>
  ) { }

  @HostListener('window:scroll')
  onWindowScroll(): void {
    this.isScrolled = window.scrollY > 12;
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.elementRef.nativeElement.contains(event.target as Node)) {
      this.isLocationOpen = false;
      this.isUserMenuOpen = false;
    }
  }

  @HostListener('document:keydown.escape')
  onEscapePress(): void {
    this.isLocationOpen = false;
    this.isUserMenuOpen = false;
  }

  submitSearch(): void {
    const search = this.searchTerm.trim();
    this.router.navigate(['/movies'], {
      queryParams: search ? { search } : {}
    });
  }

  toggleLocation(): void {
    this.isLocationOpen = !this.isLocationOpen;
    if (this.isLocationOpen) {
      this.isUserMenuOpen = false;
    }
  }

  selectCity(city: string): void {
    this.selectedCity = city;
    this.isLocationOpen = false;
  }

  toggleUserMenu(): void {
    this.isUserMenuOpen = !this.isUserMenuOpen;
    if (this.isUserMenuOpen) {
      this.isLocationOpen = false;
    }
  }

  closeUserMenu(): void {
    this.isUserMenuOpen = false;
  }

  getUserInitials(name: string | null | undefined): string {
    if (!name || !name.trim()) {
      return 'U';
    }

    const parts = name.trim().split(/\s+/);
    if (parts.length === 1) {
      return parts[0].charAt(0).toUpperCase();
    }

    return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
  }

  openLoginModal(event?: Event): void {
    event?.preventDefault();
    this.isLocationOpen = false;
    this.isUserMenuOpen = false;
    this.authModalService.openLogin();
  }

  openRegisterModal(event?: Event): void {
    event?.preventDefault();
    this.isLocationOpen = false;
    this.isUserMenuOpen = false;
    this.authModalService.openRegister();
  }

  logout(): void {
    this.closeUserMenu();

    this.authService.logout().subscribe({
      next: () => {
        this.router.navigate(['/']);
      },
      error: () => {
        // The local session is cleared by AuthService.finalize().
        this.router.navigate(['/']);
      }
    });
  }
}