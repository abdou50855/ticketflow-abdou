import { Component, EventEmitter, OnInit, Output, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BookingService } from '../../services/booking';
import { CustomerService, Customer } from '../../services/customer';
import { EventService, Event } from '../../services/event';

@Component({
  selector: 'app-booking-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './booking-form.html',
  styleUrl: './booking-form.css'
})
export class BookingFormComponent implements OnInit {
  @Output() bookingAdded = new EventEmitter<void>();
  bookingForm: FormGroup;
  customers: Customer[] = [];
  events: Event[] = [];

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private customerService: CustomerService,
    private eventService: EventService,
    private cdr: ChangeDetectorRef
  ) {
    this.bookingForm = this.fb.group({
      customerId: ['', Validators.required],
      eventId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit(): void {
    this.customerService.getCustomers().subscribe({
      next: (data) => {
        this.customers = data;
        this.cdr.detectChanges();
      }
    });

    this.eventService.getEvents().subscribe({
      next: (data) => {
        this.events = data;
        this.cdr.detectChanges();
      }
    });
  }

  onSubmit() {
    if (this.bookingForm.valid) {
      const payload = {
        customerId: Number(this.bookingForm.value.customerId),
        eventId: Number(this.bookingForm.value.eventId),
        quantity: Number(this.bookingForm.value.quantity)
      };

      this.bookingService.createBooking(payload).subscribe({
        next: () => {
          this.bookingForm.reset({ customerId: '', eventId: '', quantity: 1 });
          this.bookingAdded.emit();
        },
        error: (err) => {
          console.error(err);
          alert('Erreur lors de la réservation (vérifiez le stock ou les services).');
        }
      });
    }
  }
}
