import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({
  providedIn: 'root'
})
export class KeycloakService {
  private keycloak = new Keycloak({
    url: 'http://localhost:8180',
    realm: 'ticketflow',
    clientId: 'web-frontend'
  });

  async init(): Promise<boolean> {
    try {
      const authenticated = await this.keycloak.init({
        onLoad: 'check-sso',
        checkLoginIframe: false,
        pkceMethod: 'S256'
      });
      return authenticated;
    } catch (error) {
      console.error('Erreur initialisation Keycloak :', error);
      return false;
    }
  }

  isAuthenticated(): boolean {
    return Boolean(this.keycloak.authenticated);
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  async updateToken(minValidity = 30): Promise<string | undefined> {
    if (!this.keycloak.authenticated) {
      return undefined;
    }
    try {
      await this.keycloak.updateToken(minValidity);
    } catch {
      await this.login();
    }
    return this.keycloak.token;
  }

  getUsername(): string {
    return this.keycloak.tokenParsed?.['preferred_username'] || '';
  }

  getFullName(): string {
    const first = this.keycloak.tokenParsed?.['given_name'] || '';
    const last = this.keycloak.tokenParsed?.['family_name'] || '';
    return `${first} ${last}`.trim() || this.getUsername();
  }

  getRoles(): string[] {
    return this.keycloak.tokenParsed?.['realm_access']?.['roles'] || [];
  }

  hasRole(role: string): boolean {
    return this.getRoles().includes(role);
  }

  getPrimaryRole(): 'ADMIN' | 'ORGANIZER' | 'CUSTOMER' | null {
    if (!this.isAuthenticated()) return null;
    if (this.hasRole('ADMIN')) return 'ADMIN';
    if (this.hasRole('ORGANIZER')) return 'ORGANIZER';
    return 'CUSTOMER';
  }

  login(redirectUri?: string): Promise<void> {
    return this.keycloak.login({
      redirectUri: redirectUri || window.location.href
    });
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
