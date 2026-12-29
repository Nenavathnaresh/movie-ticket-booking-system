import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type AuthModalMode = 'login' | 'register' | null;

@Injectable({
  providedIn: 'root'
})
export class AuthModalService {
  private readonly modeSubject = new BehaviorSubject<AuthModalMode>(null);
  readonly mode$ = this.modeSubject.asObservable();

  private readonly bannerMessageSubject = new BehaviorSubject<string>('');
  readonly bannerMessage$ = this.bannerMessageSubject.asObservable();

  private returnUrl: string | null = null;

  get currentMode(): AuthModalMode {
    return this.modeSubject.value;
  }

  openLogin(returnUrl?: string, bannerMessage = ''): void {
    if (returnUrl !== undefined) {
      this.returnUrl = returnUrl;
    }
    this.bannerMessageSubject.next(bannerMessage);
    this.setBodyScrollLock(true);
    this.modeSubject.next('login');
  }

  openRegister(returnUrl?: string): void {
    if (returnUrl !== undefined) {
      this.returnUrl = returnUrl;
    }
    this.bannerMessageSubject.next('');
    this.setBodyScrollLock(true);
    this.modeSubject.next('register');
  }

  switchMode(mode: 'login' | 'register', bannerMessage = ''): void {
    this.bannerMessageSubject.next(bannerMessage);
    this.modeSubject.next(mode);
  }

  clearBanner(): void {
    this.bannerMessageSubject.next('');
  }

  consumeReturnUrl(): string | null {
    const url = this.returnUrl;
    this.returnUrl = null;
    return url;
  }

  close(): void {
    this.returnUrl = null;
    this.bannerMessageSubject.next('');
    this.setBodyScrollLock(false);
    this.modeSubject.next(null);
  }

  private setBodyScrollLock(locked: boolean): void {
    if (typeof document !== 'undefined') {
      document.body.style.overflow = locked ? 'hidden' : '';
    }
  }
}
