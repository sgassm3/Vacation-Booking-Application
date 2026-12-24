import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map } from 'rxjs';

export interface Vacation {
  id: number;
  vacation_title: string;
  description: string;
  travel_price: number;
}

export interface Excursion {
  id: number;
  excursion_title: string;
  excursion_price: number;
}

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private http = inject(HttpClient);

  readonly saved = new Set<number>();

  vacation(id: number) {
    return this.http.get<Vacation>(`/api/vacations/${id}`);
  }

  vacations() {
    return this.http.get<{ _embedded: { vacations: Vacation[] } }>('/api/vacations')
      .pipe(map(response => response._embedded.vacations));
  }

  excursions(id: number) {
    return this.http.get<{ _embedded: { excursions: Excursion[] } }>(`/api/vacations/${id}/excursions`)
      .pipe(map(response => response._embedded.excursions));
  }
}
