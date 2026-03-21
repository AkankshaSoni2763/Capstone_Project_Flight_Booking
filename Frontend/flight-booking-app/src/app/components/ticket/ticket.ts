import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-ticket',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ticket.html',
  styleUrl: './ticket.css'
})
export class TicketComponent implements OnInit {

  ticket: any = null;
  loading = true;
  error = '';
  userName = '';

  constructor(
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    const userData = localStorage.getItem('user');
    if (userData) {
      this.userName = JSON.parse(userData).name;
    }

    const bookingId = this.route.snapshot.paramMap.get('bookingId');

    // ✅ Fixed subscribe - no strikethrough
    this.http.get('http://localhost:9999/api/bookings/' + bookingId + '/ticket')
      .subscribe({
        next: (data: any) => {
          this.ticket = data;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: (err: any) => {
          this.error = 'Ticket not found.';
          this.loading = false;
          this.cdr.detectChanges();
        }
      });
  }

  downloadPdf() {
    window.print();
  }

  goHome() {
    this.router.navigate(['/home']);
  }
}
