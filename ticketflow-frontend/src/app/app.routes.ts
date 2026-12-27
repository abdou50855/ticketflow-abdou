import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './guards';
import { HomeComponent } from './components/home/home';
import { MyBookingsComponent } from './components/my-bookings/my-bookings';
import { OrganizerComponent } from './components/organizer/organizer';
import { AdminComponent } from './components/admin/admin';
import { ForbiddenComponent } from './components/forbidden/forbidden';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  {
    path: 'my-bookings',
    component: MyBookingsComponent,
    canActivate: [authGuard, roleGuard('CUSTOMER')]
  },
  {
    path: 'organizer',
    component: OrganizerComponent,
    canActivate: [authGuard, roleGuard('ORGANIZER', 'ADMIN')]
  },
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [authGuard, roleGuard('ADMIN')]
  },
  { path: 'forbidden', component: ForbiddenComponent },
  { path: '**', redirectTo: '' }
];
