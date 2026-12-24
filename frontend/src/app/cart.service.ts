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

  get total() {
    const cents = this.items.reduce((sum, item) => sum + pricePerTraveler(item), 0);
    return cents * this.travelers / 100;
  }

  save(item: CartItem, travelers: number) {
    this.travelers = travelers;
    const index = this.items.findIndex(entry => entry.vacation.id === item.vacation.id);
    if (index === -1) this.items.push(item);
    else this.items[index] = item;
  }

  remove(id: number) {
    this.items = this.items.filter(item => item.vacation.id !== id);
    if (!this.items.length) this.travelers = 1;
  }
}
