import { Component, OnInit, ChangeDetectorRef, Output, Input, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EventService, Event } from '../../services/event';
import { KeycloakService } from '../../services/keycloak';

@Component({
  selector: 'app-event-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './event-list.html',
  styleUrl: './event-list.css'
})
export class EventListComponent implements OnInit {
  events: Event[] = [];
  @Input() publicView = false;
  @Output() editClicked = new EventEmitter<Event>();

  constructor(
    private eventService: EventService,
    public keycloak: KeycloakService,
    private cdr: ChangeDetectorRef
  ) {}

  get canManage(): boolean {
    if (this.publicView) return false;
    return this.keycloak.hasRole('ADMIN') || this.keycloak.hasRole('ORGANIZER');
  }

  get isOrganizerOnly(): boolean {
    if (this.publicView) return false;
    return this.keycloak.hasRole('ORGANIZER') && !this.keycloak.hasRole('ADMIN');
  }

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents() {
    const request$ = this.isOrganizerOnly
      ? this.eventService.getMyEvents()
      : this.eventService.getEvents();

    request$.subscribe({
      next: (data) => {
        this.events = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Erreur lors de la récupération des événements :', err)
    });
  }

  editEvent(event: Event) {
    this.editClicked.emit(event);
    this.cdr.detectChanges();
  }

  deleteEvent(id: number | undefined) {
    if (id && confirm('Voulez-vous vraiment supprimer cet événement ?')) {
      this.eventService.deleteEvent(id).subscribe({
        next: () => this.loadEvents(),
        error: (err) => console.error('Erreur lors de la suppression :', err)
      });
    }
  }
}
