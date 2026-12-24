import { AsyncPipe, CurrencyPipe } from '@angular/common';
import { Component, inject, input } from '@angular/core';
import { catchError, of, Observable } from 'rxjs';
import { CatalogService, Excursion } from './catalog.service';

@Component({
  selector: 'app-excursions',
  imports: [AsyncPipe, CurrencyPipe],
  template: `
    <button type="button" [attr.aria-expanded]="open" (click)="toggle()">
      {{ open ? 'Hide excursions' : 'View excursions' }} <span>{{ open ? '−' : '+' }}</span>
    </button>
    @if (open) {
      @let items = excursions | async;
      @if (items === null) {
        <p role="status">Loading excursions…</p>
      } @else if (items === 'error') {
        <p role="alert">Couldn’t load excursions. Close and reopen to retry.</p>
      } @else {
        @for (item of items; track item.id) {
          <p class="extra">{{ item.excursion_title }} <b>+{{ item.excursion_price | currency }}</b></p>
        } @empty {
          <p>No excursions available.</p>
        }
      }
    }
  `
})
export class Excursions {
  private catalog = inject(CatalogService);
  vacationId = input.required<number>();
  open = false;
  excursions?: Observable<Excursion[] | 'error'>;

  toggle() {
    this.open = !this.open;
    if (this.open) {
      this.excursions = this.catalog.excursions(this.vacationId()).pipe(catchError(() => of('error' as const)));
    }
  }
}
