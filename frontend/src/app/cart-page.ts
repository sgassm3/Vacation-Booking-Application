import { AsyncPipe, CurrencyPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { CartService, pricePerTraveler } from './cart.service';
import { destinations } from './destinations';

interface Customer {
  id: number;
  firstName: string;
  lastName: string;
}

@Component({
  selector: 'app-cart',
  imports: [RouterLink, CurrencyPipe, AsyncPipe, FormsModule],
  templateUrl: './cart-page.html',
  styleUrl: './cart-page.css'
})
export class CartPage {
  private http = inject(HttpClient);
  private router = inject(Router);
  cart = inject(CartService);
  price = pricePerTraveler;
  places = destinations;
  customers = this.loadCustomers();
  customerId = this.cart.pending?.customerId ?? 0;
  submitting = signal(false);
  error = signal('');
  trackingNumber = signal('');

  loadCustomers() {
    return this.http.get<{ _embedded: { customers: Customer[] } }>('/api/customers').pipe(
      map(response => response._embedded.customers),
      catchError(() => of('error' as const))
    );
  }

  submit(customers: Customer[]) {
    if (this.submitting() || !this.cart.items.length) return;
    if (!this.cart.pending && !customers.some(customer => customer.id === this.customerId)) {
      this.error.set('Choose a customer before booking.');
      return;
    }

    const request = this.cart.beginCheckout(this.customerId);
    this.error.set('');
    this.submitting.set(true);
    this.http.post<{ orderTrackingNumber: string }>('/api/checkout/purchase', request.body, {
      headers: { 'Content-Type': 'application/json', 'Idempotency-Key': request.key },
      timeout: 15000
    }).subscribe({
      next: response => {
        this.submitting.set(false);
        if (!response?.orderTrackingNumber) {
          this.error.set('No tracking number received. Retry to check the booking.');
          return;
        }
        this.trackingNumber.set(response.orderTrackingNumber);
        this.cart.complete();
        this.router.navigate(['/bookings', request.customerId, response.orderTrackingNumber]);
      },
      error: (failure: HttpErrorResponse) => {
        this.submitting.set(false);
        if (failure.status === 400 || failure.status === 409) {
          this.cart.rejected();
          this.error.set(failure.error?.detail || 'Review your selection and try again.');
        } else {
          this.error.set('We couldn’t confirm the booking. Retry to check it safely.');
        }
      }
    });
  }
}
