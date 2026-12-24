import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { BookingService, Order } from './booking.service';

describe('Booking history', () => {
  let api: BookingService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(BookingService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  const order: Order = {
    orderTrackingNumber: 'first', create_date: '2026-01-01', status: 'ordered',
    package_price: 495, party_size: 1,
    _links: { cartItem: { href: 'http://localhost:8080/api/carts/1/cartItem' } }
  };

  it('requests only the selected customer’s tracked orders, newest first', () => {
    let numbers: string[] = [];
    api.orders(2).subscribe(orders => numbers = orders.map(item => item.orderTrackingNumber));
    http.expectOne('/api/customers/2/carts').flush({ _embedded: { carts: [
      order, { ...order, orderTrackingNumber: null },
      { ...order, create_date: '2026-03-01', orderTrackingNumber: 'second' }
    ] } });
    expect(numbers).toEqual(['second', 'first']);
  });

  it('handles a customer with no history', () => {
    let history: Order[] | undefined;
    api.orders(5).subscribe(orders => history = orders);
    http.expectOne('/api/customers/5/carts').flush({ _embedded: { carts: [] } });
    expect(history).toEqual([]);
  });

  it('follows the stored itinerary links including trips without excursions', () => {
    let itinerary: unknown;
    api.itinerary(order).subscribe(items => itinerary = items);
    http.expectOne('/api/carts/1/cartItem').flush({ _embedded: { cartItems: [1, 2].map(id => ({
      _links: {
        vacation: { href: `/api/cartItems/${id}/vacation` },
        excursions: { href: `/api/cartItems/${id}/excursions` }
      }
    })) } });
    http.expectOne('/api/cartItems/1/vacation').flush({ id: 1 });
    http.expectOne('/api/cartItems/2/vacation').flush({ id: 2 });
    http.expectOne('/api/cartItems/1/excursions').flush({ _embedded: { excursions: [{ id: 3 }] } });
    http.expectOne('/api/cartItems/2/excursions').flush({ _embedded: {} });
    expect(itinerary).toEqual([
      { vacation: { id: 1 }, excursions: [{ id: 3 }] },
      { vacation: { id: 2 }, excursions: [] }
    ]);
  });
});
