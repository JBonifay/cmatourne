import { Component, input } from '@angular/core';

import { Appointment } from '../models/types';

const dateFormat = new Intl.DateTimeFormat('fr-FR', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  hour: '2-digit',
  minute: '2-digit',
});

const timeFormat = new Intl.DateTimeFormat('fr-FR', {
  hour: '2-digit',
  minute: '2-digit',
});

@Component({
  selector: 'app-appointment-list',
  templateUrl: './appointment-list.html',
  styleUrl: './appointment-list.css',
})
export class AppointmentList {
  readonly appointments = input.required<Appointment[]>();

  protected formatTimeRange(appointment: Appointment): string {
    return `${dateFormat.format(new Date(appointment.start))} – ${timeFormat.format(
      new Date(appointment.end),
    )}`;
  }
}
