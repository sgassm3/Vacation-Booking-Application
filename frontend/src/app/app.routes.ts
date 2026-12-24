import { Routes } from '@angular/router';
import { Catalog } from './catalog';

import { TripDetails } from './trip-details';
import { CartPage } from './cart-page';
import { Bookings } from './bookings';

export const routes: Routes = [
  { path: '', redirectTo: 'vacations', pathMatch: 'full' },
  { path: 'vacations', component: Catalog },
  { path: 'vacations/:id', component: TripDetails },
  { path: 'cart', component: CartPage },
  { path: 'bookings', component: Bookings },
  { path: 'bookings/:customerId', component: Bookings },
  { path: 'bookings/:customerId/:tracking', component: Bookings },
  { path: '**', redirectTo: 'vacations' }
];
