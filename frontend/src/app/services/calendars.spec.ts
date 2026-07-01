import { provideHttpClient, withFetch } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { CalendarInfo } from '../models/types';
import { CalendarService } from './calendars';

const STORAGE_KEY = 'calendarvoice.selectedCalendarId';

const TOURNEES: CalendarInfo = { id: 'tournees', name: 'Tournées', primary: false, selected: true };
const PERSONNEL: CalendarInfo = {
  id: 'personnel',
  name: 'Personnel',
  primary: true,
  selected: false,
};

describe('CalendarService', () => {
  let httpTesting: HttpTestingController;
  let service: CalendarService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withFetch()), provideHttpClientTesting()],
    });
    httpTesting = TestBed.inject(HttpTestingController);
    service = TestBed.inject(CalendarService);
  });

  afterEach(() => {
    httpTesting.verify();
    localStorage.clear();
  });

  it('should expose the calendars and the backend selection after load', () => {
    service.load();

    httpTesting.expectOne('/api/calendars').flush([TOURNEES, PERSONNEL]);

    expect(service.calendars()).toEqual([TOURNEES, PERSONNEL]);
    expect(service.selectedId()).toBe('tournees');
  });

  it('should fall back to an empty list when the backend rejects the request', () => {
    service.load();

    httpTesting.expectOne('/api/calendars').flush('', { status: 401, statusText: 'Unauthorized' });

    expect(service.calendars()).toEqual([]);
    expect(service.selectedId()).toBeNull();
  });

  it('should put the selection, update the signals and persist the id', () => {
    service.load();
    httpTesting.expectOne('/api/calendars').flush([TOURNEES, PERSONNEL]);

    let notified = false;
    service.select('personnel', () => {
      notified = true;
    });

    const put = httpTesting.expectOne('/api/calendars/selected');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ id: 'personnel' });
    put.flush(null, { status: 204, statusText: 'No Content' });

    expect(service.selectedId()).toBe('personnel');
    expect(service.calendars().find((calendar) => calendar.selected)?.id).toBe('personnel');
    expect(localStorage.getItem(STORAGE_KEY)).toBe('personnel');
    expect(notified).toBe(true);
  });

  it('should restore the stored selection when the backend session was reset', () => {
    localStorage.setItem(STORAGE_KEY, 'personnel');
    let restored = false;

    service.load(() => {
      restored = true;
    });
    httpTesting.expectOne('/api/calendars').flush([TOURNEES, PERSONNEL]);

    const put = httpTesting.expectOne('/api/calendars/selected');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ id: 'personnel' });
    put.flush(null, { status: 204, statusText: 'No Content' });

    expect(service.selectedId()).toBe('personnel');
    expect(restored).toBe(true);
  });

  it('should keep the backend selection when the stored id no longer exists', () => {
    localStorage.setItem(STORAGE_KEY, 'disparu');

    service.load();
    httpTesting.expectOne('/api/calendars').flush([TOURNEES, PERSONNEL]);

    expect(service.selectedId()).toBe('tournees');
  });

  it('should not re-put when the stored id already matches the backend selection', () => {
    localStorage.setItem(STORAGE_KEY, 'tournees');

    service.load();
    httpTesting.expectOne('/api/calendars').flush([TOURNEES, PERSONNEL]);

    expect(service.selectedId()).toBe('tournees');
  });
});
