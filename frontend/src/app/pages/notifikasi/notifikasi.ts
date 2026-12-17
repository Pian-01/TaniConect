import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { NotificationService, NotificationItem } from '../../core/services/notification';

@Component({
  selector: 'app-notifikasi',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifikasi.html',
  styleUrl: './notifikasi.css'
})
export class Notifikasi {
  private router = inject(Router);
  private notificationService = inject(NotificationService);

  activeFilter = signal<string>('SEMUA');

  notifications = this.notificationService.notifications;
  unreadCount = this.notificationService.unreadCount;

  filteredNotifications = computed(() => {
    const filter = this.activeFilter();
    return this.notifications().filter(item => {
      if (filter === 'SEMUA') return true;
      if (filter === 'UNREAD') return !item.is_read;
      return item.type === filter;
    });
  });

  openNotification(item: NotificationItem) {
    this.notificationService.markAsRead(item.id);
    this.router.navigate([item.route]);
  }

  markAllAsRead() {
    this.notificationService.markAllAsRead();
  }

  getTypeLabel(type: NotificationItem['type']): string {
    const map: Record<NotificationItem['type'], string> = {
      ORDER: 'Marketplace',
      PRICE: 'Harga Pasar',
      COMMUNITY: 'Komunitas',
      CHAT: 'Pesan'
    };
    return map[type];
  }
}