import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class RegisterComponent {

  name = '';
  email = '';
  password = '';
  message = '';
  isError = false;
  submitted = false;
  showPassword = false;

  constructor(
    private http: HttpClient,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  validate(): string {
    if (!this.name.trim()) return 'Name is required.';
    if (!this.email.trim()) return 'Email is required.';
    if (!this.email.includes('@')) return 'Enter a valid email.';
    if (!this.password.trim()) return 'Password is required.';
    if (this.password.length < 6) return 'Password must be at least 6 characters.';
    return '';
  }

  register() {
    this.submitted = true;
    this.message = '';
    this.isError = false;

    const error = this.validate();
    if (error) {
      this.message = error;
      this.isError = true;
      return;
    }

    this.http.post('http://localhost:9999/user-w/signup',
      { name: this.name, email: this.email, password: this.password },
      { responseType: 'text' }
    ).subscribe({
      next: () => {
        this.message = 'Registration Successful! Redirecting to login...';
        this.isError = false;
        this.cdr.detectChanges(); // ← forces screen to update immediately
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 1500);
      },
      error: (err) => {
        if (err.status === 409) {
          this.message = 'This email is already registered. Please login.';
        } else {
          this.message = 'Server error. Please try again.';
        }
        this.isError = true;
        this.cdr.detectChanges(); // ← forces screen to update immediately
      }
    });
  }
}