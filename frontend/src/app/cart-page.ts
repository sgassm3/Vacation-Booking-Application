import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartService, pricePerTraveler } from './cart.service';

@Component({
  selector: 'app-cart',
  imports: [RouterLink, CurrencyPipe],
  template: `
    <header>
      <a class="brand" routerLink="/vacations"><img src="mark.svg" width="40" alt="">Roamly</a>
      <a routerLink="/vacations" fragment="destinations">Browse trips →</a>
    </header>
    <main>
      <small>Trip planner</small>
      <h1>Your cart</h1>
      @if (cart.items.length) {
        <p>{{ cart.travelers }} {{ cart.travelers === 1 ? 'traveler' : 'travelers' }} · All prices in USD</p>
        @for (item of cart.items; track item.vacation.id) {
          <article>
            <div><h2>{{ item.vacation.vacation_title }}</h2>
              <b>{{ price(item) * cart.travelers / 100 | currency }}</b>
            </div>
            @for (extra of item.excursions; track extra.id) { <p>{{ extra.excursion_title }}</p> }
            <nav>
              <a [routerLink]="['/vacations', item.vacation.id]">Edit trip</a>
              <button (click)="cart.remove(item.vacation.id)">Remove</button>
            </nav>
          </article>
        }
        <div aria-live="polite">Cart total <b>{{ cart.total | currency }}</b></div>
        <p>Trips are held in this page until you refresh. No booking has been placed.</p>
      } @else {
        <p>Your cart is empty.</p>
        <a class="primary" routerLink="/vacations" fragment="destinations">Choose a destination →</a>
      }
    </main>
  `,
  styles: `
    main { max-width: 690px; margin: 5vh auto; }
    h1 { font-size: 54px; }
    h2 { font-size: 30px; }
    article { padding: 22px; margin: 18px 0; }
    div { display: flex; align-items: center; justify-content: space-between; font-size: 20px; }
    nav { border-top: 1px solid #deded5; padding-top: 12px; margin-top: 16px; }
    button { color: #994326; }
    p { color: #526862; }
  `
})
export class CartPage {
  cart = inject(CartService);
  price = pricePerTraveler;
}
