import { Routes } from '@angular/router';
import { Bookings } from './bookings';
import { CartPage } from './cart-page';
import { Catalog } from './catalog';
import { TripDetails } from './trip-details';

export const routes: Routes = [
  { path: '', redirectTo: 'vacations', pathMatch: 'full' },
  { path: 'vacations', component: Catalog, title: 'Destinations | Roamly' },
  { path: 'saved', component: Catalog, title: 'Saved trips | Roamly' },
  { path: 'vacations/:id', component: TripDetails, title: 'Plan your trip | Roamly' },
  { path: 'cart', component: CartPage, title: 'Your cart | Roamly' },
  { path: 'bookings', component: Bookings, title: 'Bookings | Roamly' },
  { path: 'bookings/:customerId', component: Bookings, title: 'Booking history | Roamly' },
  { path: 'bookings/:customerId/:tracking', component: Bookings, title: 'Booking details | Roamly' },
  { path: '**', redirectTo: 'vacations' }
];
