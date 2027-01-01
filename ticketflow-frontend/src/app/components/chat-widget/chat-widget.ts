import { ChangeDetectorRef, Component, ElementRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AssistantService } from '../../services/assistant';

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
export class ChatWidgetComponent {
  @ViewChild('messagesContainer') private messagesContainer?: ElementRef<HTMLDivElement>;

  isOpen = false;
  isLoading = false;
  inputText = '';

  quickPrompts = [
    'Quels sont les événements disponibles ?',
    'Quelles sont mes réservations ?',
    'Y a-t-il des places restantes ?'
  ];

  messages: ChatMessage[] = [
    {
      role: 'assistant',
      text: 'Bonjour ! Je suis l’assistant IA TicketFlow. Pose-moi une question sur les événements, les places disponibles ou tes réservations.',
      time: new Date()
    }
  ];

  constructor(
    private assistantService: AssistantService,
    private cdr: ChangeDetectorRef
  ) {}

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
