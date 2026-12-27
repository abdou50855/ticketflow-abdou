import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { KeycloakService } from './services/keycloak';

/** Non connecté : redirection vers Keycloak, puis retour sur la page demandée. */
export const authGuard: CanActivateFn = (_route, state) => {
  const keycloak = inject(KeycloakService);
  if (keycloak.isAuthenticated()) {
    return true;
  }
  const targetUrl = `${window.location.origin}${state.url}`;
  keycloak.login(targetUrl);
  return false;
};

/** Laisse passer si l'utilisateur a AU MOINS un des rôles, sinon page « accès refusé ». */
export const roleGuard = (...wanted: string[]): CanActivateFn => () => {
  const keycloak = inject(KeycloakService);
  const router = inject(Router);
  const roles = keycloak.getRoles();
  return wanted.some((r) => roles.includes(r)) || router.parseUrl('/forbidden');
};
