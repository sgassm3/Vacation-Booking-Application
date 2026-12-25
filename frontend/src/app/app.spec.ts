import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { Catalog } from './catalog';
import { routes } from './app.routes';

describe('Vacation catalog', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()]
    });
  });

  const trips = [
    { id: 1, vacation_title: 'Sedona', travel_price: 495, description: 'Red rock trails' },
    { id: 2, vacation_title: 'Portland', travel_price: 445, description: 'Lighthouse trail' }
  ];

  it('combines state search and the per-traveler budget', () => {
    const catalog = TestBed.createComponent(Catalog).componentInstance;
    catalog.query = ' MAINE ';
    catalog.budget = 445;
    expect(catalog.results(trips)).toEqual([trips[1]]);
    catalog.budget = 400;
    expect(catalog.results(trips)).toEqual([]);
  });

  it('sorts by price without changing the featured order', () => {
    const catalog = TestBed.createComponent(Catalog).componentInstance;
    catalog.sort = 'low';
    expect(catalog.results(trips).map(trip => trip.id)).toEqual([2, 1]);
    catalog.reset();
    expect(catalog.results(trips).map(trip => trip.id)).toEqual([1, 2]);
  });

  it('filters saved destinations and removes them when unselected', () => {
    const catalog = TestBed.createComponent(Catalog).componentInstance;
    catalog.toggleSaved(1);
    catalog.reset(true);
    expect(catalog.results(trips)).toEqual([trips[0]]);
    catalog.toggleSaved(1);
    expect(catalog.results(trips)).toEqual([]);
  });

  it('keeps saved trips accessible from the shared navigation', async () => {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    const page = fixture.nativeElement as HTMLElement;
    fixture.detectChanges();
    await router.navigateByUrl('/vacations');
    fixture.detectChanges();
    http.expectOne('/api/vacations').flush({ _embedded: { vacations: trips } });
    fixture.detectChanges();
    page.querySelector<HTMLButtonElement>('.save')!.click();
    await router.navigateByUrl('/saved');
    fixture.detectChanges();
    http.expectOne('/api/vacations').flush({ _embedded: { vacations: trips } });
    fixture.detectChanges();
    expect(page.querySelectorAll('article')).toHaveLength(1);
    expect(page.querySelector('article')?.textContent).toContain('Sedona');
    page.querySelector<HTMLButtonElement>('.save')!.click();
    fixture.detectChanges();
    expect(page.textContent).toContain('No saved trips yet');
    http.verify();
  });

  it('opens the catalog and loads excursions on demand', async () => {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    await TestBed.inject(Router).navigateByUrl('/');
    fixture.detectChanges();
    http.expectOne('/api/vacations').flush({
      _embedded: { vacations: [{ id: 1, vacation_title: 'Sedona', travel_price: 495 }] }
    });
    fixture.detectChanges();
    const page = fixture.nativeElement as HTMLElement;
    expect(page.textContent).toContain('Sedona');
    expect(page.textContent).toContain('$495');
    http.expectNone('/api/vacations/1/excursions');
    page.querySelector<HTMLButtonElement>('app-excursions button')!.click();
    fixture.detectChanges();
    http.expectOne('/api/vacations/1/excursions').flush({
      _embedded: { excursions: [{ id: 2, excursion_title: 'Hike', excursion_price: 55 }] }
    });
    fixture.detectChanges();
    expect(page.textContent).toContain('Hike');
    expect(page.textContent).toContain('$55.00');
    http.verify();
  });
});
