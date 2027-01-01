import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { CustomerService } from './services/customer';
import { KeycloakService } from './services/keycloak';
import { BellComponent } from './components/bell/bell';
import { ChatWidgetComponent } from './components/chat-widget/chat-widget';
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    BellComponent,
    ChatWidgetComponent
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  constructor(
    public keycloak: KeycloakService,
    private customerService: CustomerService
  ) {}

  ngOnInit(): void {
    if (this.keycloak.isAuthenticated()) {
      this.customerService.getMe().subscribe({
        error: () => {}
      });
    }
  }

  get roleLabel(): string {
    const role = this.keycloak.getPrimaryRole();
    if (role === 'ADMIN') return 'ADMIN';
    if (role === 'ORGANIZER') return 'ORGANIZER';
    if (role === 'CUSTOMER') return 'CUSTOMER';
    return '';
  }

  get isAdmin(): boolean {
    return this.keycloak.hasRole('ADMIN');
  }

  get isOrganizer(): boolean {
    return this.keycloak.hasRole('ORGANIZER');
  }

  get isCustomer(): boolean {
    return this.keycloak.hasRole('CUSTOMER');
  }
}
