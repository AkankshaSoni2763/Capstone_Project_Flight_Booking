import { Component, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginComponent {

  email = '';
  password = '';
  message = '';
  isError = false;

  constructor(private router: Router, private zone: NgZone) {}

  login() {
    this.message = '';

    fetch('http://localhost:9999/user-r/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        email: this.email,
        password: this.password
      })
    })
    .then(res => res.json())
    .then(data => {
      this.zone.run(() => {
        if (data.message && data.message.includes('successful')) {
          localStorage.setItem('user', JSON.stringify(data));
          this.router.navigate(['/home']);
        } else {
          this.message = 'Invalid email or password.';
          this.isError = true;
        }
      });
    })
    .catch(() => {
      this.zone.run(() => {
        this.message = 'Server error. Please try again.';
        this.isError = true;
      });
    });
  }
}