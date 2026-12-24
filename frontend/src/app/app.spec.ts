import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('Vacation catalog', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()]
    });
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
    page.querySelector('button')!.click();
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
