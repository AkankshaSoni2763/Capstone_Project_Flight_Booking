import { Component, NgZone, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomeComponent implements OnInit {

  source = '';
  destination = '';
  date = '';
  fromList: any[] = [];
  toList: any[] = [];
  submitted = false;

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private zone: NgZone
  ) {}

  ngOnInit() {
    this.source = this.route.snapshot.queryParams['source'] || '';
    this.destination = this.route.snapshot.queryParams['destination'] || '';
    this.date = this.route.snapshot.queryParams['travelDate'] || '';
  }

  onFromType() {
    if (this.source.length >= 2) {
      fetch(`http://localhost:9999/api/flights/airports/search?keyword=${this.source}`)
        .then(res => res.json())
        .then(data => {
          this.zone.run(() => { this.fromList = data; });
        });
    } else {
      this.fromList = [];
    }
  }

  onToType() {
    if (this.destination.length >= 2) {
      fetch(`http://localhost:9999/api/flights/airports/search?keyword=${this.destination}`)
        .then(res => res.json())
        .then(data => {
          this.zone.run(() => { this.toList = data; });
        });
    } else {
      this.toList = [];
    }
  }

  pickFrom(airport: any) {
    this.source = airport.city;
    this.fromList = [];
  }

  pickTo(airport: any) {
    this.destination = airport.city;
    this.toList = [];
  }

  swap() {
    const temp = this.source;
    this.source = this.destination;
    this.destination = temp;
  }

  search() {
    this.submitted = true;
    if (!this.source || !this.destination || !this.date) {
      return;
    }
    this.submitted = false;
    this.router.navigate(['/search-results'], {
      queryParams: {
        source: this.source,
        destination: this.destination,
        travelDate: this.date
      }
    });
  }
}