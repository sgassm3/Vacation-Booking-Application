import { AsyncPipe, CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { CatalogService, Excursion, Vacation } from './catalog.service';
import { CartService, pricePerTraveler } from './cart.service';
import { destinations } from './destinations';

@Component({
  selector: 'app-trip-details',
  imports: [AsyncPipe, CurrencyPipe, RouterLink],
  templateUrl: './trip-details.html',
  styleUrl: './trip-details.css'
})
export class TripDetails {
  private router = inject(Router);
  private catalog = inject(CatalogService);
  private id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  cart = inject(CartService);
  existing = this.cart.items.find(item => item.vacation.id === this.id);
  travelers = this.cart.travelers;
  selected = new Set(this.existing?.excursions.map(item => item.id));
  places = destinations;
  trip = this.load();

  load() {
    return forkJoin({
      vacation: this.catalog.vacation(this.id),
      excursions: this.catalog.excursions(this.id)
    }).pipe(catchError(() => of('error' as const)));
  }

  toggle(id: number) {
    if (this.selected.has(id)) this.selected.delete(id);
    else this.selected.add(id);
  }

  selection(vacation: Vacation, excursions: Excursion[]) {
    const item = { vacation, excursions: excursions.filter(item => this.selected.has(item.id)) };
    return { item, total: pricePerTraveler(item) * this.travelers / 100 };
  }

  add(vacation: Vacation, excursions: Excursion[]) {
    this.cart.save({ vacation, excursions }, this.travelers);
    this.router.navigateByUrl('/cart');
  }
}
