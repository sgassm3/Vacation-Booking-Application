import { AsyncPipe, CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { catchError, of } from 'rxjs';
import { CatalogService } from './catalog.service';
import { Excursions } from './excursions';

@Component({
  selector: 'app-catalog',
  imports: [AsyncPipe, CurrencyPipe, Excursions],
  templateUrl: './catalog.html'
})
export class Catalog {
  private catalog = inject(CatalogService);
  vacations = this.load();

  load() {
    return this.catalog.vacations().pipe(catchError(() => of('error' as const)));
  }
}
