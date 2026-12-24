import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { vi } from 'vitest';
import { CartPage } from './cart-page';
import { CartService } from './cart.service';

describe('Checkout', () => {
  const customers = [{ id: 1, firstName: 'Alex', lastName: 'Reed' }];
  const endpoint = '/api/checkout/purchase';
  let page: CartPage;
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    page = TestBed.createComponent(CartPage).componentInstance;
    http = TestBed.inject(HttpTestingController);
    page.cart.save({
      vacation: { id: 1, vacation_title: 'Sedona', travel_price: 495, description: '' },
      excursions: [{ id: 2, excursion_title: 'Hike', excursion_price: 55 }]
    }, 2);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  it('requires an existing customer', () => {
    page.customerId = 999;
    page.submit(customers);
    expect(page.error()).toContain('Choose a customer');
    http.expectNone(endpoint);
  });

  it('submits once and clears the stored cart after confirmation', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    page.customerId = 1;
    page.submit(customers);
    page.submit(customers);
    const request = http.expectOne({ method: 'POST', url: endpoint });
    expect(JSON.parse(request.request.body)).toEqual({
      customer: { id: 1 },
      cart: { party_size: 2, package_price: 1100 },
      cartItems: [{ vacation: { id: 1 }, excursions: [{ id: 2 }] }]
    });
    request.flush({ orderTrackingNumber: 'confirmed' });
    expect(page.trackingNumber()).toBe('confirmed');
    expect(navigate).toHaveBeenCalledWith(['/bookings', 1, 'confirmed']);
    expect(new CartService().items).toHaveLength(0);
  });

  it('keeps the exact request and key across a network failure and reload', () => {
    page.customerId = 1;
    page.submit(customers);
    const first = http.expectOne(endpoint);
    first.error(new ProgressEvent('error'));
    const restored = new CartService();
    expect(restored.total).toBe(1100);
    const retry = restored.beginCheckout(1);
    expect(retry.key).toBeTruthy();
    expect(retry.key).toBe(first.request.headers.get('Idempotency-Key'));
    expect(retry.body).toBe(first.request.body);
  });

  it('lets the customer edit the cart after a validation error', () => {
    page.customerId = 1;
    page.submit(customers);
    http.expectOne(endpoint).flush({ detail: 'Price changed' }, { status: 400, statusText: 'Bad Request' });
    expect(page.error()).toBe('Price changed');
    expect(page.cart.pending).toBeUndefined();
    expect(new CartService().items).toHaveLength(1);
  });
});
