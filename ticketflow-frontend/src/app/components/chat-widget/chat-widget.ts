import { ChangeDetectorRef, Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AssistantService } from '../../services/assistant';
import { KeycloakService } from '../../services/keycloak';

export interface ChatMessage {
  role: 'user' | 'assistant';
  text: string;
  time: Date;
}

@Component({
  selector: 'app-chat-widget',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat-widget.html',
  styleUrl: './chat-widget.css'
})
export class ChatWidgetComponent implements OnInit {
  @ViewChild('messagesContainer') private messagesContainer?: ElementRef<HTMLDivElement>;

  isOpen = false;
  isLoading = false;
  inputText = '';
  quickPrompts: string[] = [];
  messages: ChatMessage[] = [];

  constructor(
    private assistantService: AssistantService,
    private keycloak: KeycloakService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.initForCurrentRole();
  }

  private initForCurrentRole(): void {
    const role = this.keycloak.getPrimaryRole();
    if (role === 'ORGANIZER') {
      this.quickPrompts = [
        'Quels événements sont publiés ?',
        'Combien de places restent sur les événements ?',
        'Quels sont les tarifs en MAD ?'
      ];
      this.messages = [
        {
          role: 'assistant',
          text: 'Bonjour ! Je suis l’assistant IA TicketFlow (espace Organisateur). Pose-moi une question sur le catalogue d’événements, les tarifs ou les capacités restantes.',
          time: new Date()
        }
      ];
    } else if (role === 'ADMIN') {
      this.quickPrompts = [
        'Liste tous les événements du catalogue',
        'Quelle est la capacité restante par événement ?',
        'Quels événements gratuits sont disponibles ?'
      ];
      this.messages = [
        {
          role: 'assistant',
          text: 'Bonjour ! Je suis l’assistant IA TicketFlow (espace Administrateur). Pose-moi une question sur l’ensemble des événements, leurs capacités ou leurs tarifs.',
          time: new Date()
        }
      ];
    } else {
      this.quickPrompts = [
        'Quels sont les événements disponibles ?',
        'Quelles sont mes réservations ?',
        'Y a-t-il des places restantes ?'
      ];
      this.messages = [
        {
          role: 'assistant',
          text: 'Bonjour ! Je suis l’assistant IA TicketFlow. Pose-moi une question sur les événements, les places disponibles ou tes réservations.',
          time: new Date()
        }
      ];
    }
  }

  toggle(): void {
    this.isOpen = !this.isOpen;
    this.cdr.detectChanges();
    if (this.isOpen) {
      this.scrollToBottom();
    }
  }

  sendPrompt(prompt: string): void {
    this.inputText = prompt;
    this.send();
  }

  send(): void {
    const trimmed = this.inputText.trim();
    if (!trimmed || this.isLoading) {
      return;
    }

    this.messages.push({
      role: 'user',
      text: trimmed,
      time: new Date()
    });
    this.inputText = '';
    this.isLoading = true;
    this.cdr.detectChanges();
    this.scrollToBottom();

    this.assistantService.sendMessage(trimmed).subscribe({
      next: (res) => {
        this.messages.push({
          role: 'assistant',
          text: res.reply,
          time: new Date()
        });
        this.isLoading = false;
        this.cdr.detectChanges();
        this.scrollToBottom();
      },
      error: (err) => {
        const msg =
          err.status === 429
            ? 'Trop de requêtes envoyées. Patiente quelques secondes avant de réessayer.'
            : 'Désolé, l’assistant est temporairement indisponible. Réessaie dans un instant.';
        this.messages.push({
          role: 'assistant',
          text: msg,
          time: new Date()
        });
        this.isLoading = false;
        this.cdr.detectChanges();
        this.scrollToBottom();
      }
    });
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  formatText(text: string): string {
    const escaped = text
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
    return escaped.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = this.messagesContainer?.nativeElement;
      if (el) {
        el.scrollTop = el.scrollHeight;
      }
    }, 30);
  }
}
