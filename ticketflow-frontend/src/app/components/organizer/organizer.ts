import { Component, ViewChild } from '@angular/core';
import { EventFormComponent } from '../event-form/event-form';
import { EventListComponent } from '../event-list/event-list';
import { BookingListComponent } from '../booking-list/booking-list';
import { Event } from '../../services/event';

@Component({
  selector: 'app-organizer',
  standalone: true,
  imports: [EventFormComponent, EventListComponent, BookingListComponent],
  template: `
    <section class="split-view" style="margin-bottom: 2rem;">
      <div class="panel-form">
        <app-event-form [eventToEdit]="eventToEdit" (eventAdded)="refreshEvents()"></app-event-form>
      </div>
      <div class="panel-list">
        <app-event-list (editClicked)="onEditEvent($event)"></app-event-list>
      </div>
    </section>

    <div class="panel-list">
      <app-booking-list></app-booking-list>
    </div>
  `
})
export class OrganizerComponent {
  @ViewChild(EventListComponent) eventList?: EventListComponent;
  eventToEdit: Event | null = null;

  onEditEvent(event: Event) {
    this.eventToEdit = { ...event };
  }

  refreshEvents() {
    this.eventToEdit = null;
    this.eventList?.loadEvents();
  }
}
