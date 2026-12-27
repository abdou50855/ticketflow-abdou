import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div style="max-width: 520px; margin: 4rem auto; background: #fff; padding: 2rem; border-radius: 12px; text-align: center; box-shadow: 0 4px 16px rgba(15,23,42,0.08); border: 1px solid #fecaca;">
      <div style="font-size: 3rem; margin-bottom: 0.5rem;">🚫</div>
      <h2 style="color: #991b1b; margin-top: 0;">Accès refusé (403)</h2>
      <p style="color: #475569; margin-bottom: 1.5rem;">
        Votre rôle actuel ne permet pas d'accéder à cette page.
      </p>
      <a routerLink="/" style="display: inline-block; padding: 0.65rem 1.25rem; background: #1e3a8a; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600;">
        ← Retour au catalogue public
      </a>
    </div>
  `
})
export class ForbiddenComponent {}
