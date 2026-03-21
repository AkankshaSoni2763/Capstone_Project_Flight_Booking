import { Routes } from '@angular/router';
import { HomeComponent } from './components/home/home';
import { RegisterComponent } from './components/register/register';
import { LoginComponent } from './components/login/login';
import { SearchResultsComponent } from './components/search/search';
import { BookingComponent } from './components/booking/booking';
import { PaymentComponent } from './components/payment/payment';
import { TicketComponent } from './components/ticket/ticket';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'login', component: LoginComponent },
  { path: 'search-results', component: SearchResultsComponent },
  { path: 'booking/:flightId', component: BookingComponent },
  { path: 'payment/:bookingId', component: PaymentComponent },
  { path: 'ticket/:bookingId', component: TicketComponent }
];