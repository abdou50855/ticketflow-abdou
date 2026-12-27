import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { EventListComponent } from '../event-list/event-list';
import { KeycloakService } from '../../services/keycloak';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink, EventListComponent],
  template: `
    <div style="margin-bottom: 1.25rem; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem; background: #ffffff; padding: 1.25rem 1.5rem; border-radius: 12px; border: 1px solid #e2e8f0;">
      <div>
        <h2 style="margin: 0 0 0.25rem 0; color: #0f172a;">🎟️ Découvrez les événements TicketFlow</h2>
        <p style="margin: 0; color: #64748b; font-size: 0.9rem;">
          Catalogue public en lecture libre — identifiez-vous pour réserver vos places ou gérer vos événements.
        </p>
      </div>
      <div>
        <button *ngIf="!keycloak.isAuthenticated()" (click)="keycloak.login()"
                style="padding: 0.65rem 1.25rem; background: #1e3a8a; color: #fff; border: none; border-radius: 8px; font-weight: 600; cursor: pointer;">
          🔐 S'identifier pour réserver
        </button>
        <a *ngIf="keycloak.hasRole('CUSTOMER')" routerLink="/my-bookings"
           style="padding: 0.65rem 1.25rem; background: #16a34a; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600;">
          🎫 Réserver / Mes réservations
        </a>
        <a *ngIf="keycloak.hasRole('ORGANIZER') || keycloak.hasRole('ADMIN')" routerLink="/organizer"
           style="padding: 0.65rem 1.25rem; background: #d97706; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600;">
          📅 Aller à l'espace organisateur
        </a>
      </div>
    </div>

    <div class="panel-list">
      <app-event-list [publicView]="true"></app-event-list>
    </div>
  `
})
export class HomeComponent {
  constructor(public keycloak: KeycloakService) {}
}
