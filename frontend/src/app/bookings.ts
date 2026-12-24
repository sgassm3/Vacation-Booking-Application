import { AsyncPipe, CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, combineLatest, map, of, switchMap } from 'rxjs';
import { BookingService } from './booking.service';
import { destinations } from './destinations';

@Component({
  selector: 'app-bookings',
  imports: [AsyncPipe, CurrencyPipe, DatePipe, TitleCasePipe, RouterLink],
  templateUrl: './bookings.html',
  styleUrl: './bookings.css'
})
export class Bookings {
  private api = inject(BookingService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  get tracking() { return this.route.snapshot.paramMap.get('tracking'); }
  places = destinations;
  page = this.load();

  choose(id: string) {
    this.router.navigate(['/bookings', id]);
  }

  load() {
    return combineLatest([this.route.paramMap, this.api.customers()]).pipe(
      switchMap(([params, customers]) => {
        const id = Number(params.get('customerId'));
        const customer = customers.find(person => person.id === id);
        const history = customer ? this.api.orders(customer.id) : of([]);
        return history.pipe(map(orders => {
          const order = orders.find(entry => entry.orderTrackingNumber === this.tracking);
          const itinerary = order ? this.api.itinerary(order).pipe(catchError(() => of('error' as const))) : null;
          return { customers, customer, orders, order, itinerary };
        }));
      }),
      catchError(() => of('error' as const))
    );
  }
}

