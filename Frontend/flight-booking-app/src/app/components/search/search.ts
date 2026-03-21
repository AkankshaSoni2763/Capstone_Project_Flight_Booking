import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-search-results',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './search.html',
  styleUrl: './search.css'
})
export class SearchResultsComponent implements OnInit {

  allFlights: any[] = [];
  flights: any[] = [];
  loading = true;
  error = '';
  source = '';
  destination = '';
  travelDate = '';
  sortBy = 'price';
  maxPrice = 10000;
  airlines: string[] = [];
  selectedAirlines: string[] = [];

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.source = this.route.snapshot.queryParams['source'] || '';
    this.destination = this.route.snapshot.queryParams['destination'] || '';
    this.travelDate = this.route.snapshot.queryParams['travelDate'] || '';

    this.http.post('http://localhost:9999/api/bookings/search', {
      source: this.source,
      destination: this.destination,
      travelDate: this.travelDate
    }).subscribe({
      next: (data: any) => {
        this.allFlights = data;
        this.flights = data;
        this.airlines = [...new Set(data.map((f: any) => f.aircraftName))] as string[];
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.error = 'Failed to load flights.';
        this.cdr.detectChanges();
      }
    });
  }

  getDuration(dep: string, arr: string): string {
    if (!dep || !arr) return '';
    const [dh, dm] = dep.split(':').map(Number);
    const [ah, am] = arr.split(':').map(Number);
    let mins = (ah * 60 + am) - (dh * 60 + dm);
    if (mins < 0) mins += 24 * 60;
    const h = Math.floor(mins / 60);
    const m = mins % 60;
    return `${h}h ${m}m`;
  }

  toggleAirline(airline: string) {
    if (this.selectedAirlines.includes(airline)) {
      this.selectedAirlines = this.selectedAirlines.filter(a => a !== airline);
    } else {
      this.selectedAirlines.push(airline);
    }
    this.applyFilters();
  }

  applyFilters() {
    let result = [...this.allFlights];
    if (this.selectedAirlines.length > 0) {
      result = result.filter(f => this.selectedAirlines.includes(f.aircraftName));
    }
    result = result.filter(f => f.finalPrice <= this.maxPrice);
    this.flights = result;
  }

  sortFlights(by: string) {
    this.sortBy = by;
    if (by === 'price') {
      this.flights.sort((a, b) => a.finalPrice - b.finalPrice);
    } else if (by === 'seats') {
      this.flights.sort((a, b) => b.availableSeats - a.availableSeats);
    }
  }

  filterByPrice() {
    this.applyFilters();
  }

  clearFilters() {
    this.flights = [...this.allFlights];
    this.sortBy = 'price';
    this.maxPrice = 10000;
    this.selectedAirlines = [];
  }

  book(flight: any) {
    localStorage.setItem('selectedFlight', JSON.stringify({
      ...flight,
      travelDate: this.travelDate
    }));
    this.router.navigate(['/booking', flight.flightId]);
  }

  back() {
    this.router.navigate(['/home']);
  }
}