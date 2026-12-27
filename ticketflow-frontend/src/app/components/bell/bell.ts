import { Component, OnDestroy, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { fetchEventSource } from '@microsoft/fetch-event-source';
import { KeycloakService } from '../../services/keycloak';

export interface NotificationItem {
  id: number;
  topic: string;
  message: string;
  status: string;
  sentAt: string;
}

class FatalError extends Error {}

@Component({
  selector: 'app-bell',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div style="position: relative; display: inline-block;">
      <button (click)="toggleDropdown()"
              title="Notifications temps réel"
              style="position: relative; background: rgba(255,255,255,0.12); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 8px; padding: 0.45rem 0.75rem; cursor: pointer; font-size: 1.05rem;">
        🔔
        <span *ngIf="unreadCount > 0"
              style="position: absolute; top: -6px; right: -6px; background: #ef4444; color: #fff; font-size: 0.7rem; font-weight: 700; padding: 1px 6px; border-radius: 999px;">
          {{ unreadCount }}
        </span>
      </button>

      <div *ngIf="open"
           style="position: absolute; right: 0; top: 115%; width: 340px; max-height: 360px; overflow-y: auto; background: #ffffff; color: #1e293b; border-radius: 10px; box-shadow: 0 10px 25px rgba(15,23,42,0.25); border: 1px solid #e2e8f0; z-index: 1000; padding: 0.75rem;">
        <div style="display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #e2e8f0; padding-bottom: 0.5rem; margin-bottom: 0.5rem;">
          <strong style="font-size: 0.9rem;">🔔 Notifications ({{ notifications.length }})</strong>
          <button (click)="refresh()" style="border: none; background: none; color: #2563eb; cursor: pointer; font-size: 0.8rem;">Actualiser</button>
        </div>

        <div *ngIf="notifications.length === 0" style="font-size: 0.85rem; color: #64748b; padding: 0.5rem 0;">
          Aucune notification pour le moment.
        </div>

        <div *ngFor="let n of notifications"
             style="padding: 0.5rem; border-radius: 6px; background: #f8fafc; margin-bottom: 0.4rem; border-left: 3px solid #2563eb; font-size: 0.82rem;">
          <div style="font-weight: 700; color: #1e3a8a;">{{ n.topic }}</div>
          <div style="color: #334155; word-break: break-word;">{{ n.message }}</div>
          <small style="color: #94a3b8;">{{ n.sentAt | date:'short' }}</small>
        </div>
      </div>
    </div>
  `
})
export class BellComponent implements OnInit, OnDestroy {
  notifications: NotificationItem[] = [];
  unreadCount = 0;
  open = false;
  private stop?: AbortController;

  constructor(
    private http: HttpClient,
    private keycloak: KeycloakService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (this.keycloak.isAuthenticated()) {
      this.refresh();
      this.connect();
    }
  }

  ngOnDestroy(): void {
    this.disconnect();
  }

  toggleDropdown(): void {
    this.open = !this.open;
    if (this.open) {
      this.unreadCount = 0;
    }
  }

  refresh(): void {
    this.http.get<NotificationItem[]>('/api/notifications').subscribe({
      next: (data) => {
        this.notifications = [...data].reverse().slice(0, 15);
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  private async connect(): Promise<void> {
    this.disconnect();
    const controller = new AbortController();
    this.stop = controller;

    const token = await this.keycloak.updateToken(30);
    if (!token) return;

    fetchEventSource('/api/notifications/stream', {
      headers: { Authorization: `Bearer ${token}` },
      signal: controller.signal,
      openWhenHidden: true,
      async onopen(res) {
        if (!res.ok) {
          throw new FatalError(`stream ${res.status}`);
        }
      },
      onmessage: (msg) => {
        if (msg.event === 'notification') {
          this.unreadCount++;
          this.refresh();
        }
      },
      onerror: (err) => {
        if (err instanceof FatalError) {
          throw err;
        }
      }
    });
  }

  private disconnect(): void {
    this.stop?.abort();
  }
}
