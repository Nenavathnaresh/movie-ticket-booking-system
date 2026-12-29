import { AfterViewInit, Component, ElementRef, OnDestroy, ViewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import { AuthModalService } from '../../core/services/auth-modal.service';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink, LucideAngularModule],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css'
})
export class FooterComponent implements AfterViewInit, OnDestroy {
  @ViewChild('footerRoot') footerRoot?: ElementRef<HTMLElement>;

  currentYear = new Date().getFullYear();
  isInView = false;

  private observer?: IntersectionObserver;

  constructor(private authModalService: AuthModalService) { }

  ngAfterViewInit(): void {
    const element = this.footerRoot?.nativeElement;

    if (
      !element ||
      typeof IntersectionObserver === 'undefined' ||
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    ) {
      this.isInView = true;
      return;
    }

    this.observer = new IntersectionObserver(
      entries => {
        if (entries.some(entry => entry.isIntersecting)) {
          this.isInView = true;
          this.observer?.disconnect();
          this.observer = undefined;
        }
      },
      { threshold: 0.08, rootMargin: '0px 0px -24px 0px' }
    );

    this.observer.observe(element);
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }

  openLogin(event: Event): void {
    event.preventDefault();
    this.authModalService.openLogin();
  }

  openRegister(event: Event): void {
    event.preventDefault();
    this.authModalService.openRegister();
  }

  scrollToTop(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
