import { TestBed } from '@angular/core/testing';

import { Appointment } from '../models/types';
import { AppointmentList } from './appointment-list';

describe('AppointmentList', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [AppointmentList] }).compileComponents();
  });

  function render(appointments: Appointment[]): HTMLElement {
    const fixture = TestBed.createComponent(AppointmentList);
    fixture.componentRef.setInput('appointments', appointments);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('should display a weekly badge for recurring appointments', () => {
    const element = render([
      {
        id: '1',
        title: 'Prise de sang — Mme Colette',
        start: '2026-06-16T15:00:00',
        end: '2026-06-16T15:30:00',
        recurring: true,
      },
    ]);

    expect(element.querySelector('.appointment-recurring')?.textContent).toContain(
      'chaque semaine',
    );
  });

  it('should not display a badge for one-off appointments', () => {
    const element = render([
      {
        id: '2',
        title: 'Pansement — M. Martin',
        start: '2026-06-17T09:00:00',
        end: '2026-06-17T09:30:00',
        recurring: false,
      },
    ]);

    expect(element.querySelector('.appointment-recurring')).toBeNull();
  });
});
