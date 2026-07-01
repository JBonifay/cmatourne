import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { CalendarInfo } from '../../models/types';
import { VoiceChatPage } from './voice-chat-page';

const DEMO_CALENDAR: CalendarInfo = {
  id: 'primary',
  name: 'Agenda principal',
  primary: true,
  selected: true,
};

describe('VoiceChatPage', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [VoiceChatPage],
      providers: [provideRouter([]), provideHttpClient(withFetch()), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
    localStorage.clear();
  });

  function createPage(
    billing: { enabled: boolean; active: boolean },
    calendars: CalendarInfo[] = [DEMO_CALENDAR],
  ): ComponentFixture<VoiceChatPage> {
    const fixture = TestBed.createComponent(VoiceChatPage);
    httpTesting
      .expectOne('/api/me')
      .flush({ authenticated: true, email: 'aline@example.fr', name: 'Aline' });
    httpTesting.expectOne('/api/billing/status').flush(billing);
    httpTesting.expectOne('/api/appointments').flush([
      {
        id: '1',
        title: 'Prise de sang — Mme Colette',
        start: '2026-06-16T15:00:00',
        end: '2026-06-16T15:30:00',
        recurring: true,
      },
    ]);
    fixture.detectChanges();
    const paywalled = billing.enabled && !billing.active;
    if (!paywalled) {
      httpTesting.expectOne('/api/calendars').flush(calendars);
      fixture.detectChanges();
    }
    return fixture;
  }

  it('should show the chat and the appointments when the subscription is active', () => {
    const fixture = createPage({ enabled: true, active: true });

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('app-message-list')).not.toBeNull();
    expect(page.textContent).not.toContain('Votre essai est terminé');
    expect(page.textContent).toContain('aline@example.fr');
    expect(page.textContent).toContain('Se déconnecter');
    expect(page.textContent).toContain('chaque semaine');
  });

  it('should show the paywall instead of the chat when billing is enabled and inactive', () => {
    const fixture = createPage({ enabled: true, active: false });

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('app-message-list')).toBeNull();
    expect(page.textContent).toContain("Votre essai est terminé ou vous n'êtes pas encore abonné.");
    expect(page.textContent).toContain("S'abonner — 9 €/mois");
  });

  it('should keep full access when billing is disabled', () => {
    const fixture = createPage({ enabled: false, active: false });

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('app-message-list')).not.toBeNull();
    expect(page.textContent).not.toContain('Votre essai est terminé');
  });

  it('should hide the calendar selector when there is a single calendar', () => {
    const fixture = createPage({ enabled: true, active: true });

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('.calendar-picker')).toBeNull();
  });

  it('should not load the calendars when the user is paywalled', () => {
    createPage({ enabled: true, active: false });

    httpTesting.expectNone('/api/calendars');
  });

  it('should list the calendars and mark the primary one when several exist', () => {
    const fixture = createPage({ enabled: true, active: true }, [
      { id: 'tournees', name: 'Tournées', primary: false, selected: true },
      { id: 'personnel', name: 'Personnel', primary: true, selected: false },
    ]);

    const select = fixture.nativeElement.querySelector('.calendar-picker select');
    expect(select).toBeInstanceOf(HTMLSelectElement);
    const labels = Array.from((select as HTMLSelectElement).options).map((option) =>
      option.textContent?.trim(),
    );
    expect(labels).toEqual(['Tournées', 'Personnel (principal)']);
    expect((select as HTMLSelectElement).value).toBe('tournees');
    expect(fixture.nativeElement.textContent).toContain('Agenda :');
  });

  it('should put the new selection then reload the appointments on change', () => {
    const fixture = createPage({ enabled: true, active: true }, [
      { id: 'tournees', name: 'Tournées', primary: false, selected: true },
      { id: 'personnel', name: 'Personnel', primary: true, selected: false },
    ]);

    const select: HTMLSelectElement = fixture.nativeElement.querySelector(
      '.calendar-picker select',
    );
    select.value = 'personnel';
    select.dispatchEvent(new Event('change'));

    const put = httpTesting.expectOne('/api/calendars/selected');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ id: 'personnel' });
    put.flush(null, { status: 204, statusText: 'No Content' });

    httpTesting.expectOne('/api/appointments').flush([]);
    expect(localStorage.getItem('calendarvoice.selectedCalendarId')).toBe('personnel');
  });
});
