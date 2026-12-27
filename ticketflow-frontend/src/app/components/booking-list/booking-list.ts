import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BookingService, Booking } from '../../services/booking';
import { PaymentService } from '../../services/payment';
import { EventService } from '../../services/event';
import { KeycloakService } from '../../services/keycloak';
import { httpMessage } from '../../shared/format';

@Component({
  selector: 'app-booking-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './booking-list.html',
  styleUrl: './booking-list.css'
})
export class BookingListComponent implements OnInit {
  bookings: Booking[] = [];
  eventMap: Record<number, string> = {};

  selectedBookingForPayment: Booking | null = null;
  simulationScenario: 'SUCCESS' | 'INSUFFICIENT_FUNDS' | 'CARD_DECLINED' = 'SUCCESS';
  isProcessing = false;

  constructor(
    private bookingService: BookingService,
    private paymentService: PaymentService,
    private eventService: EventService,
    public keycloak: KeycloakService,
    private cdr: ChangeDetectorRef
  ) {}

  get isCustomerOnly(): boolean {
    return this.keycloak.hasRole('CUSTOMER') && !this.keycloak.hasRole('ADMIN') && !this.keycloak.hasRole('ORGANIZER');
  }

  get canCancelOrPay(): boolean {
    return this.keycloak.hasRole('CUSTOMER') || this.keycloak.hasRole('ADMIN');
  }

  ngOnInit(): void {
    this.eventService.getEvents().subscribe({
      next: (events) => {
        for (const ev of events) {
          if (ev.id != null) {
            this.eventMap[ev.id] = ev.title;
          }
        }
        this.cdr.detectChanges();
      }
    });
    this.loadBookings();
  }

  loadBookings() {
    const request$ = this.isCustomerOnly
      ? this.bookingService.getMyBookings()
      : this.bookingService.getBookings();

    request$.subscribe({
      next: (data) => {
        this.bookings = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Erreur chargement réservations :', err)
    });
  }

  openPaymentModal(b: Booking) {
    this.selectedBookingForPayment = b;
    this.simulationScenario = 'SUCCESS';
    this.isProcessing = false;
  }

  closePaymentModal() {
    this.selectedBookingForPayment = null;
    this.isProcessing = false;
  }

  submitSimulatedPayment() {
    const b = this.selectedBookingForPayment;
    if (!b || !b.id) return;

    this.isProcessing = true;
    const isSuccess = this.simulationScenario === 'SUCCESS';

    this.paymentService.simulatePayment(b.id, b.totalAmount || 0, isSuccess).subscribe({
      next: () => {
        this.closePaymentModal();
        const msg = isSuccess
          ? '💳 Paiement par carte accepté ! Confirmation de votre billet via Kafka...'
          : this.simulationScenario === 'INSUFFICIENT_FUNDS'
            ? '❌ Paiement refusé : Solde insuffisant. Annulation automatique de la réservation...'
            : '❌ Paiement refusé : Carte expirée / rejetée par la banque. Réservation annulée...';
        alert(msg);
        setTimeout(() => this.loadBookings(), 1000);
      },
      error: (err) => {
        this.isProcessing = false;
        console.error(err);
        alert(httpMessage(err));
      }
    });
  }

  cancelBooking(id: number | undefined) {
    if (id && confirm('Voulez-vous vraiment annuler cette réservation ?')) {
      this.bookingService.cancelBooking(id).subscribe({
        next: () => this.loadBookings(),
        error: (err) => alert(httpMessage(err))
      });
    }
  }
}
