import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthService } from './auth';

describe('AuthService', () => {
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should expose the authenticated user from /api/me', () => {
    const service = TestBed.inject(AuthService);
    expect(service.loading()).toBe(true);

    httpTesting
      .expectOne('/api/me')
      .flush({ authenticated: true, email: 'aline@example.fr', name: 'Aline' });

    expect(service.loading()).toBe(false);
    expect(service.authenticated()).toBe(true);
    expect(service.email()).toBe('aline@example.fr');
    expect(service.name()).toBe('Aline');
  });

  it('should stay unauthenticated when /api/me reports an anonymous visitor', () => {
    const service = TestBed.inject(AuthService);

    httpTesting.expectOne('/api/me').flush({ authenticated: false });

    expect(service.loading()).toBe(false);
    expect(service.authenticated()).toBe(false);
    expect(service.email()).toBeNull();
  });

  it('should stay unauthenticated when /api/me fails', () => {
    const service = TestBed.inject(AuthService);

    httpTesting
      .expectOne('/api/me')
      .flush('', { status: 500, statusText: 'Internal Server Error' });

    expect(service.loading()).toBe(false);
    expect(service.authenticated()).toBe(false);
  });
});
