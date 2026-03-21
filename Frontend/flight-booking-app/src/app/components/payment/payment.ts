import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payment.html',
  styleUrl: './payment.css'
})
export class PaymentComponent implements OnInit {

  booking: any = null;
  bookingId: any;

  selectedMethod = 'UPI';

  upiId = '';
  cardNumber = '';
  cardExpiry = '';
  cardCvv = '';

  submitted = false;
  isSuccess = false;
  isError = false;    // shows red box message on same form
  message = '';
  isLoading = false;

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    this.bookingId = this.route.snapshot.paramMap.get('bookingId');
    const data = localStorage.getItem('currentBooking');
    if (data) {
      this.booking = JSON.parse(data);
    }
  }

  selectMethod(method: string) {
    this.selectedMethod = method;
    this.submitted = false;
    this.isError = false;
    this.message = '';
  }

  pay() {
    this.submitted = true;
    this.isError = false;
    this.message = '';

    // Frontend validation
    if (this.selectedMethod === 'UPI') {
      if (!this.upiId) return;
    } else {
      if (!this.cardNumber || !this.cardExpiry || !this.cardCvv) return;
    }

      this.isLoading = true;

    const user = JSON.parse(localStorage.getItem('user') || '{}');

    const body = {
      bookingId: this.bookingId,
      userId: user.id,
      amount: this.booking.amount,
      paymentMode: this.selectedMethod,
      cardNumber: this.cardNumber,
      cardExpiry: this.cardExpiry,
      cardCvv: this.cardCvv,
      upiId: this.upiId
    };

    this.http.post('http://localhost:9999/api/payments/process', body).subscribe({
      next: (res: any) => {
         this.isLoading = false;
        if (res.paymentStatus === 'SUCCESS') {
          // Show green success card
          this.isSuccess = true;
          this.message = 'Payment successful! Your booking is confirmed.';
        } else {
          // Show red error box on same form - user can fix and retry
          this.isError = true;
          this.message = res.message || 'Payment failed. Please check your details.';
        }
      },
      error: () => {
        this.isLoading = false;
        this.isError = true;
        this.message = 'Payment service error. Please try again.';
      }
    });
  }

  goToTicket() {
    this.router.navigate(['/ticket', this.bookingId]);
  }

  goHome() {
    this.router.navigate(['/home']);
  }
}