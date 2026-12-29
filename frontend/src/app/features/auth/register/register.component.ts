
import { Component, EventEmitter, Input, Output } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
  AbstractControl,
  ValidationErrors
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import { AuthService } from '../../../core/services/auth.service';

function passwordMatchValidator(
  control: AbstractControl
): ValidationErrors | null {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  if (!password || !confirmPassword) {
    return null;
  }

  return password === confirmPassword
    ? null
    : { passwordMismatch: true };
}

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    LucideAngularModule
  ],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {

  @Input() isModal = false;
  @Output() switchToLogin = new EventEmitter<void>();
  @Output() registered = new EventEmitter<string>();

  isSubmitting = false;
  errorMessage = '';
  successMessage = '';
  showPassword = false;
  showConfirmPassword = false;

  registerForm = this.fb.nonNullable.group({
    name: [
      '',
      [
        Validators.required,
        Validators.maxLength(100)
      ]
    ],
    email: [
      '',
      [
        Validators.required,
        Validators.email
      ]
    ],
    phoneNumber: [
      '',
      [
        Validators.required,
        Validators.pattern(/^[6-9][0-9]{9}$/)
      ]
    ],
    password: [
      '',
      [
        Validators.required,
        Validators.minLength(6),
        Validators.maxLength(72)
      ]
    ],
    confirmPassword: [
      '',
      Validators.required
    ]
  }, {
    validators: passwordMatchValidator
  });

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) { }

  get name() {
    return this.registerForm.controls.name;
  }

  get email() {
    return this.registerForm.controls.email;
  }

  get phoneNumber() {
    return this.registerForm.controls.phoneNumber;
  }

  get password() {
    return this.registerForm.controls.password;
  }

  get confirmPassword() {
    return this.registerForm.controls.confirmPassword;
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPasswordVisibility(): void {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  onSwitchToLogin(event: Event): void {
    if (this.isModal) {
      event.preventDefault();
      this.switchToLogin.emit();
    }
  }

  submitRegistration(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    if (this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;

    const { confirmPassword, ...request } =
      this.registerForm.getRawValue();

    this.authService.register(request).subscribe({
      next: response => {
        if (response.success) {
          const message = response.message || 'Registration successful. Please sign in.';
          this.successMessage = message;
          this.isSubmitting = false;

          if (this.isModal) {
            this.registered.emit(message);
          } else {
            this.router.navigate(['/login'], {
              queryParams: {
                registered: 'true'
              }
            });
          }
        } else {
          this.errorMessage = response.message || 'Registration failed.';
          this.isSubmitting = false;
        }
      },
      error: error => {
        this.errorMessage =
          error.error?.message ||
          'Unable to create account. Please try again.';

        this.isSubmitting = false;
      }
    });
  }
}
