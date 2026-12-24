import { Routes } from '@angular/router';
import { Catalog } from './catalog';

export const routes: Routes = [
  { path: '', redirectTo: 'vacations', pathMatch: 'full' },
  { path: 'vacations', component: Catalog },
  { path: '**', redirectTo: 'vacations' }
];
