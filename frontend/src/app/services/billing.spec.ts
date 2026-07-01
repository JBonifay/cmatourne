import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { BillingService } from './billing';

describe('BillingService', () => {
  let httpTesting: HttpTestingController;
  let service: BillingService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });
    httpTesting = TestBed.inject(HttpTestingController);
    service = TestBed.inject(BillingService);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should expose the billing status from /api/billing/status', () => {
    service.load();
    expect(service.loading()).toBe(true);

    httpTesting.expectOne('/api/billing/status').flush({ enabled: true, active: false });

    expect(service.loading()).toBe(false);
    expect(service.enabled()).toBe(true);
    expect(service.active()).toBe(false);
  });

  it('should grant full access when the billing status cannot be loaded', () => {
    service.load();

    httpTesting
      .expectOne('/api/billing/status')
      .flush('', { status: 500, statusText: 'Internal Server Error' });

    expect(service.loading()).toBe(false);
    expect(service.enabled()).toBe(false);
  });
});
