import { AsyncPipe, CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, of } from 'rxjs';
import { CatalogService, Vacation } from './catalog.service';
import { Excursions } from './excursions';

const destinations: Partial<Record<string, [string, string]>> = {
  Sedona: ['Arizona', 'sedona'],
  'Key West': ['Florida', 'keys'],
  'Lake Tahoe': ['California', 'tahoe'],
  Portland: ['Maine', 'portland'],
  'Santa Fe': ['New Mexico', 'santafe'],
  Maui: ['Hawaii', 'maui']
};

@Component({
  selector: 'app-catalog',
  imports: [AsyncPipe, CurrencyPipe, FormsModule, Excursions],
  templateUrl: './catalog.html'
})
export class Catalog {
  private catalog = inject(CatalogService);
  vacations = this.load();
  query = '';
  budget = 0;
  sort = '';
  savedOnly = false;
  saved = new Set<number>();
  places = destinations;

  load() {
    return this.catalog.vacations().pipe(catchError(() => of('error' as const)));
  }

  results(trips: Vacation[]) {
    const search = this.query.trim().toLowerCase();
    const matches = trips.filter(trip => {
      const state = destinations[trip.vacation_title]?.[0] ?? '';
      return (!this.savedOnly || this.saved.has(trip.id))
        && (!this.budget || trip.travel_price <= this.budget)
        && `${trip.vacation_title} ${state} ${trip.description}`.toLowerCase().includes(search);
    });
    if (this.sort === 'low') matches.sort((a, b) => a.travel_price - b.travel_price);
    if (this.sort === 'high') matches.sort((a, b) => b.travel_price - a.travel_price);
    return matches;
  }

  reset(savedOnly = false) {
    this.savedOnly = savedOnly;
    this.query = '';
    this.budget = 0;
    this.sort = '';
  }

  toggleSaved(id: number) {
    if (this.saved.has(id)) this.saved.delete(id);
    else this.saved.add(id);
  }
}
