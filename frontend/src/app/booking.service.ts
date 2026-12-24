import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { forkJoin, map, of, switchMap } from 'rxjs';
import { Excursion, Vacation } from './catalog.service';

interface Customer {
  id: number;
  firstName: string;
  lastName: string;
}

interface Link {
  href: string;
}

export interface Order {
  orderTrackingNumber: string;
  create_date: string;
  status: string;
  party_size: number;
  package_price: number;
  _links: { cartItem: Link };
}

interface Item {
  _links: { vacation: Link; excursions: Link };
}

@Injectable({ providedIn: 'root' })
export class BookingService {
  private http = inject(HttpClient);

  customers() {
    return this.http.get<{ _embedded: { customers: Customer[] } }>('/api/customers')
      .pipe(map(response => response._embedded.customers));
  }

  orders(customerId: number) {
    return this.http.get<{ _embedded: { carts?: Order[] } }>(`/api/customers/${customerId}/carts`)
      .pipe(map(response => (response._embedded?.carts ?? [])
        .filter(order => order.orderTrackingNumber)
        .sort((a, b) => Date.parse(b.create_date) - Date.parse(a.create_date))));
  }

  // Follow Spring Data REST's relationship links through the same API proxy.
  private related<T>(link: Link) {
    return this.http.get<T>(new URL(link.href, location.origin).pathname);
  }

  itinerary(order: Order) {
    return this.related<{ _embedded: { cartItems?: Item[] } }>(order._links.cartItem).pipe(
      switchMap(response => {
        const items = response._embedded?.cartItems ?? [];
        if (!items.length) return of([]);
        return forkJoin(items.map(item => forkJoin({
          vacation: this.related<Vacation>(item._links.vacation),
          excursions: this.related<{ _embedded: { excursions?: Excursion[] } }>(item._links.excursions)
            .pipe(map(response => response._embedded?.excursions ?? []))
        })));
      })
    );
  }
}
