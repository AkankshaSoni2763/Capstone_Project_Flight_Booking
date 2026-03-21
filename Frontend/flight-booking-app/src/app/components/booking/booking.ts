import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpClient } from '@angular/common/http'; // Added HttpClient for better API calls

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './booking.html',
  styleUrl: './booking.css'
})
export class BookingComponent implements OnInit {

  flight: any = null;
  user: any = null;
  loading = false;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private http: HttpClient // Injected HttpClient
  ) {}

  // Moved local storage logic to ngOnInit (best practice)
  ngOnInit() {
    const flightData = localStorage.getItem('selectedFlight');
    const userData = localStorage.getItem('user');

    if (flightData) {
      this.flight = JSON.parse(flightData);
    }

    if (userData) {
      this.user = JSON.parse(userData);
    } else {
      this.router.navigate(['/login']);
    }
  }

  confirmBooking() {
    this.loading = true;
    this.error = '';

    const payload = {
      userId: this.user.id,
      flightId: this.flight.flightId,
      flightNumber: this.flight.flightNumber,
      source: this.flight.source,
      destination: this.flight.destination,
      travelDate: this.flight.travelDate,
      amount: this.flight.finalPrice
    };

    
    this.http.post('http://localhost:9999/api/bookings/initiate', payload)
      .subscribe({
        next: (data: any) => {
          localStorage.setItem('currentBooking', JSON.stringify(data));
          this.router.navigate(['/payment', data.bookingId]);
        },
        error: (err) => {
          console.error("Booking Error:", err);
          this.error = 'Booking failed. Please try again.';
          this.loading = false;
        }
      });
  }

  back() {
   
    if (this.flight) {
      this.router.navigate(['/home'], {
        queryParams: {
          source: this.flight.source,
          destination: this.flight.destination,
          travelDate: this.flight.travelDate
        }
      });
    } else {
      this.router.navigate(['/home']);
    }
  }
}