import { Component, EventEmitter, OnInit, Output, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BookingService } from '../../services/booking';
import { EventService, Event } from '../../services/event';
import { KeycloakService } from '../../services/keycloak';
import { httpMessage } from '../../shared/format';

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
  events: Event[] = [];

  constructor(
    private fb: FormBuilder,
    private bookingService: BookingService,
    private eventService: EventService,
    public keycloak: KeycloakService,
    private cdr: ChangeDetectorRef
  ) {
    this.bookingForm = this.fb.group({
      eventId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]]
    });
  }

  get selectedEvent(): Event | undefined {
    const id = Number(this.bookingForm.value.eventId);
    return this.events.find(e => e.id === id);
  }

  get estimatedTotal(): number {
    const ev = this.selectedEvent;
    if (!ev || ev.free || ev.price <= 0) return 0;
    return ev.price * Number(this.bookingForm.value.quantity || 1);
  }

  ngOnInit(): void {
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
        eventId: Number(this.bookingForm.value.eventId),
        quantity: Number(this.bookingForm.value.quantity)
      };

      this.bookingService.createBooking(payload).subscribe({
        next: (created) => {
          const msg = created.status === 'CONFIRMED'
            ? '🎟️ Réservation gratuite confirmée immédiatement !'
            : '⏳ Réservation enregistrée ! Paiement en cours de validation...';
          alert(msg);
          this.bookingForm.reset({ eventId: '', quantity: 1 });
          this.bookingAdded.emit();
        },
        error: (err) => {
          console.error(err);
          alert(httpMessage(err));
        }
      });
    }
  }
}
