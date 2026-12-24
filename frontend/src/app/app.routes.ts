import { Routes } from '@angular/router';
import { Catalog } from './catalog';

import { TripDetails } from './trip-details';
import { CartPage } from './cart-page';

export const routes: Routes = [
  { path: '', redirectTo: 'vacations', pathMatch: 'full' },
  { path: 'vacations', component: Catalog },
  { path: 'vacations/:id', component: TripDetails },
  { path: 'cart', component: CartPage },
  { path: '**', redirectTo: 'vacations' }
];
