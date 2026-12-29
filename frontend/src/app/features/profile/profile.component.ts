
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { LucideAngularModule } from 'lucide-angular';

import { UserService } from '../../core/services/user.service';
import { AuthService } from '../../core/services/auth.service';

import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LucideAngularModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {

  user: User | null = null;

  isLoading = false;
  isUpdating = false;
  isChangingPassword = false;

  showCurrentPassword = false;
  showNewPassword = false;
  showConfirmPassword = false;

  successMessage = '';
  errorMessage = '';

  profileForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    phoneNumber: ['', [
      Validators.required,
      Validators.maxLength(20)
    ]]
  });

  passwordForm = this.fb.nonNullable.group({
    currentPassword: ['', Validators.required],
    newPassword: ['', [
      Validators.required,
      Validators.minLength(6),
      Validators.maxLength(25)
    ]],
    confirmNewPassword: ['', Validators.required]
  });

  constructor(
    private fb: FormBuilder,
    private userService: UserService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {

    const userId = this.authService.getCurrentUser()?.userId;

    if (!userId) {
      this.errorMessage = 'Unable to identify the logged-in user.';
      return;
    }

    this.isLoading = true;

    this.userService.getUserById(userId).subscribe({

      next: response => {

        this.user = response.data;

        this.profileForm.patchValue({
          name: response.data.name,
          phoneNumber: response.data.phoneNumber
        });

        this.isLoading = false;
      },

      error: error => {

        this.errorMessage =
          error.error?.message || 'Unable to load your profile.';

        this.isLoading = false;
      }

    });
  }

  updateProfile(): void {

    this.successMessage = '';
    this.errorMessage = '';

    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    if (this.isUpdating) return;

    this.isUpdating = true;

    this.userService.updateProfile(
      this.profileForm.getRawValue()
    ).subscribe({

      next: response => {
        this.user = response.data;
        this.successMessage = response.message ||
          'Profile updated successfully.';
        this.authService.updateCurrentUserProfile(response.data);
        this.isUpdating = false;
      },

      error: error => {

        this.errorMessage =
          error.error?.message || 'Unable to update profile.';

        this.isUpdating = false;
      }

    });
  }

  changePassword(): void {

    this.successMessage = '';
    this.errorMessage = '';

    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    if (this.isChangingPassword) return;

    const request = this.passwordForm.getRawValue();

    if (request.newPassword !== request.confirmNewPassword) {
      this.errorMessage = 'New password and confirm password do not match.';
      return;
    }

    this.isChangingPassword = true;

    this.userService.changePassword(request).subscribe({

      next: response => {

        this.successMessage = response.message ||
          'Password changed successfully.';

        this.passwordForm.reset();
        this.showCurrentPassword = false;
        this.showNewPassword = false;
        this.showConfirmPassword = false;

        this.isChangingPassword = false;
      },

      error: error => {

        this.errorMessage =
          error.error?.message || 'Unable to change password.';

        this.isChangingPassword = false;
      }

    });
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

  retry(): void {
    this.errorMessage = '';
    this.loadProfile();
  }
}
