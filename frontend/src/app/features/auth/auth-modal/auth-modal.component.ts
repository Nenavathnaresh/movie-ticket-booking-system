import { AsyncPipe } from '@angular/common';
import { Component, HostListener } from '@angular/core';
import { LucideAngularModule } from 'lucide-angular';
import { AuthModalService } from '../../../core/services/auth-modal.service';
import { LoginComponent } from '../login/login.component';
import { RegisterComponent } from '../register/register.component';

@Component({
  selector: 'app-auth-modal',
  standalone: true,
  imports: [
    AsyncPipe,
    LucideAngularModule,
    LoginComponent,
    RegisterComponent
  ],
  templateUrl: './auth-modal.component.html',
  styleUrl: './auth-modal.component.css'
})
export class AuthModalComponent {
  mode$ = this.authModalService.mode$;
  bannerMessage$ = this.authModalService.bannerMessage$;

  constructor(public authModalService: AuthModalService) { }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.authModalService.currentMode) {
      this.close();
    }
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) {
      this.close();
    }
  }

  switchTo(mode: 'login' | 'register'): void {
    this.authModalService.switchMode(mode);
  }

  close(): void {
    this.authModalService.close();
  }
}
