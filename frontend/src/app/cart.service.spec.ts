import { CartService, pricePerTraveler } from './cart.service';

describe('Trip cart', () => {
  beforeEach(() => sessionStorage.clear());
  const sedona = {
    vacation: { id: 1, vacation_title: 'Sedona', travel_price: 495, description: '' },
    excursions: [{ id: 1, excursion_title: 'Guided canyon hike', excursion_price: 55 }]
  };
  const keys = {
    vacation: { id: 2, vacation_title: 'Key West', travel_price: 695, description: '' },
    excursions: []
  };

  it('applies one party size to every destination and excursion', () => {
    const cart = new CartService();
    cart.save(sedona, 1);
    cart.save(keys, 2);
    expect(cart.total).toBe(2490);
  });

  it('replaces an edited destination without duplicating it', () => {
    const cart = new CartService();
    cart.save(sedona, 2);
    cart.save(keys, 2);
    cart.save({ ...sedona, excursions: [] }, 2);
    expect(cart.items.length).toBe(2);
    expect(cart.total).toBe(2380);
  });

  it('resets the party size when the last trip is removed', () => {
    const cart = new CartService();
    cart.save(sedona, 2);
    cart.remove(1);
    expect(cart.travelers).toBe(1);
    expect(cart.total).toBe(0);
  });

  it('adds fractional prices in cents', () => {
    expect(pricePerTraveler({
      vacation: { ...sedona.vacation, travel_price: 495.10 },
      excursions: [{ ...sedona.excursions[0], excursion_price: 55.20 }]
    })).toBe(55030);
  });
});
