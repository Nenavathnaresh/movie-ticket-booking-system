
import { Component, EventEmitter, Input, Output } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import { AuthModalService } from '../../../core/services/auth-modal.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    LucideAngularModule
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  @Input() isModal = false;
  @Input() successBanner = '';
  @Output() switchToRegister = new EventEmitter<void>();
  @Output() authSuccess = new EventEmitter<void>();

  isSubmitting = false;
  errorMessage = '';
  showPassword = false;

  loginForm = this.fb.nonNullable.group({
    email: [
      '',
      [
        Validators.required,
        Validators.email
      ]
    ],
    password: [
      '',
      Validators.required
    ]
  });

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private authModalService: AuthModalService,
    private router: Router
  ) { }

  get email() {
    return this.loginForm.controls.email;
  }

  get password() {
    return this.loginForm.controls.password;
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  onSwitchToRegister(event: Event): void {
    if (this.isModal) {
      event.preventDefault();
      this.switchToRegister.emit();
    }
  }

  submitLogin(): void {
    this.errorMessage = '';
    this.successBanner = '';

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    if (this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;

    this.authService.login(this.loginForm.getRawValue()).subscribe({
      next: response => {
        if (response.success && response.data) {
          const returnUrl = this.authModalService.consumeReturnUrl();
          if (this.isModal) {
            this.authSuccess.emit();
            if (returnUrl) {
              this.router.navigateByUrl(returnUrl);
            }
          } else {
            this.router.navigateByUrl(returnUrl || '/');
          }
        } else {
          this.errorMessage = response.message || 'Login failed.';
        }

        this.isSubmitting = false;
      },
      error: error => {
        this.errorMessage =
          error.error?.message ||
          'Invalid email or password. Please try again.';

        this.isSubmitting = false;
      }
    });
  }
}
