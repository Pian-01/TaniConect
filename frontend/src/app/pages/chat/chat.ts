import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../core/services/chat';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat.html',
  styleUrl: './chat.css'
})
export class Chat {
  chatService = inject(ChatService);
  authService = inject(AuthService);

  messageInput = '';
  callNotice = signal<string | null>(null);

  conversations = this.chatService.filteredConversations;
  activeChat = this.chatService.activeConversation;

  get currentUserId(): number {
    return this.authService.currentUser()?.id || 1;
  }

  get currentUserName(): string {
    return this.authService.currentUser()?.name || 'Alfian Ishaq';
  }

  openFirstConversation() {
    const list = this.conversations();
    if (list.length > 0) {
      this.chatService.selectConversation(list[0].id);
    }
  }

  triggerCall(type: 'Voice Call' | 'Video Call', partnerName: string) {
    this.callNotice.set(`Menghubungkan ${type} dengan ${partnerName}...`);
    setTimeout(() => this.callNotice.set(null), 3000);
  }

  send() {
    const active = this.activeChat();
    if (!active || !this.messageInput.trim()) return;

    this.chatService.sendMessage(
      active.id,
      this.currentUserId,
      this.currentUserName,
      this.messageInput
    );
    this.messageInput = '';
  }

  sendQuickReply(text: string) {
    this.messageInput = text;
    this.send();
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .map(n => n[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }
}