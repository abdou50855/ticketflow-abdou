import { Component, ViewChild } from '@angular/core';
import { BookingFormComponent } from '../booking-form/booking-form';
import { BookingListComponent } from '../booking-list/booking-list';

@Component({
  selector: 'app-my-bookings',
  standalone: true,
  imports: [BookingFormComponent, BookingListComponent],
  template: `
    <section class="split-view">
      <div class="panel-form">
        <app-booking-form (bookingAdded)="refresh()"></app-booking-form>
      </div>
      <div class="panel-list">
        <app-booking-list></app-booking-list>
      </div>
    </section>
  `
})
export class MyBookingsComponent {
  @ViewChild(BookingListComponent) bookingList?: BookingListComponent;

  refresh() {
    this.bookingList?.loadBookings();
    setTimeout(() => this.bookingList?.loadBookings(), 1500);
  }
}
