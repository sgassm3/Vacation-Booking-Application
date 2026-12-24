import { Injectable } from '@angular/core';
import { Excursion, Vacation } from './catalog.service';

export interface CartItem {
  vacation: Vacation;
  excursions: Excursion[];
}

// Keep the arithmetic in cents until the result is ready to display.
export function pricePerTraveler({ vacation, excursions }: CartItem) {
  let cents = Math.round(vacation.travel_price * 100);
  for (const excursion of excursions) {
    cents += Math.round(excursion.excursion_price * 100);
  }
  return cents;
}

@Injectable({ providedIn: 'root' })
export class CartService {
  items: CartItem[] = [];
  travelers = 1;
  pending?: { key: string; customerId: number; body: string };
  private readonly storageKey = 'roamly.cart.v1';

  constructor() {
    const stored = sessionStorage.getItem(this.storageKey);
    if (!stored) return;
    try {
      const cart = JSON.parse(stored);
      if (Array.isArray(cart.items) && Number.isInteger(cart.travelers) && cart.travelers > 0) {
        this.items = cart.items;
        this.travelers = cart.travelers;
        this.pending = cart.pending;
      }
    } catch {
      sessionStorage.removeItem(this.storageKey);
    }
  }

  private persist() {
    const { items, travelers, pending } = this;
    sessionStorage.setItem(this.storageKey, JSON.stringify({ items, travelers, pending }));
  }

  beginCheckout(customerId: number) {
    // After a lost response, Spring requires the same key and exact request body.
    if (this.pending) return this.pending;
    const body = JSON.stringify({
      customer: { id: customerId },
      cart: { party_size: this.travelers, package_price: this.total },
      cartItems: this.items.map(item => ({
        vacation: { id: item.vacation.id },
        excursions: item.excursions.map(extra => ({ id: extra.id }))
      }))
    });
    this.pending = { key: crypto.randomUUID(), customerId, body };
    this.persist();
    return this.pending;
  }

  rejected() {
    this.pending = undefined;
    this.persist();
  }

  complete() {
    this.items = [];
    this.travelers = 1;
    this.pending = undefined;
    sessionStorage.removeItem(this.storageKey);
  }

  get total() {
    const cents = this.items.reduce((sum, item) => sum + pricePerTraveler(item), 0);
    return cents * this.travelers / 100;
  }

  save(item: CartItem, travelers: number) {
    if (this.pending) return;
    this.travelers = travelers;
    const index = this.items.findIndex(entry => entry.vacation.id === item.vacation.id);
    if (index === -1) this.items.push(item);
    else this.items[index] = item;
    this.persist();
  }

  remove(id: number) {
    if (this.pending) return;
    this.items = this.items.filter(item => item.vacation.id !== id);
    if (!this.items.length) this.travelers = 1;
    this.persist();
  }
}
