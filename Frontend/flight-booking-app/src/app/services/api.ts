import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class ApiService {

  url = 'http://localhost:9999';

  constructor(private http: HttpClient) {}

  signup(data: any) {
    return this.http.post(`${this.url}/user-w/signup`, data, { responseType: 'text' });
  }

  login(data: any) {
    return this.http.post(`${this.url}/user-r/login`, data);
  }

  searchAirports(keyword: string) {
    return this.http.get(`${this.url}/api/flights/airports/search?keyword=${keyword}`);
  }

  searchFlights(data: any) {
    return this.http.post(`${this.url}/api/bookings/search`, data);
  }

  initiateBooking(data: any) {
    return this.http.post(`${this.url}/api/bookings/initiate`, data);
  }

  processPayment(data: any) {
    return this.http.post(`${this.url}/api/payments/process`, data);
  }

  getTicket(bookingId: any) {
    return this.http.get(`${this.url}/api/bookings/${bookingId}/ticket`);
  }
}