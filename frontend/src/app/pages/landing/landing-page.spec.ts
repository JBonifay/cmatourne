import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { LandingPage } from './landing-page';

describe('LandingPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LandingPage],
      providers: [provideRouter([]), provideHttpClient(withFetch()), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should invite an anonymous visitor to sign in with Google', () => {
    const fixture = TestBed.createComponent(LandingPage);
    httpTesting.expectOne('/api/me').flush({ authenticated: false });
    fixture.detectChanges();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain('Se connecter avec Google');
    expect(page.textContent).toContain('Gérez votre tournée à la voix');
    expect(page.textContent).toContain('9 €');
    expect(page.textContent).toContain("14 jours d'essai");
  });

  it('should let an authenticated user open the application', () => {
    const fixture = TestBed.createComponent(LandingPage);
    httpTesting
      .expectOne('/api/me')
      .flush({ authenticated: true, email: 'aline@example.fr', name: 'Aline' });
    fixture.detectChanges();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain("Ouvrir l'application");
    const appLink = page.querySelector<HTMLAnchorElement>('a.cta');
    expect(appLink?.getAttribute('href')).toBe('/app');
  });
});
