import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

export interface NotificationItem {
  id: number;
  type: 'ORDER' | 'PRICE' | 'COMMUNITY' | 'CHAT';
  title: string;
  message: string;
  time: string;
  is_read: boolean;
  route: string;
}

@Component({
  selector: 'app-notifikasi',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifikasi.html',
  styleUrl: './notifikasi.css'
})
export class Notifikasi {
  private router = inject(Router);

  activeFilter = signal<string>('SEMUA');

  notifications = signal<NotificationItem[]>([
    {
      id: 1,
      type: 'CHAT',
      title: 'Pesan Negosiasi Baru dari Rendra Wijaya',
      message: 'Siap Pak, besok pagi saya ambil 25 kg Cabai Merah Keriting di Pujon ya.',
      time: '10 menit yang lalu',
      is_read: false,
      route: '/chat'
    },
    {
      id: 2,
      type: 'PRICE',
      title: 'Kenaikan Harga Cabai Merah Keriting (+8.6%)',
      message: 'Harga rata-rata di Pasar Induk Gadang naik menjadi Rp 38.000/kg hari ini.',
      time: '1 jam yang lalu',
      is_read: false,
      route: '/harga-komoditas'
    },
    {
      id: 3,
      type: 'COMMUNITY',
      title: 'Budi Santoso mengomentari diskusi Anda',
      message: 'Menanggapi topik "Tips mengatasi keriting daun pada tanaman cabai saat musim hujan".',
      time: '2 jam yang lalu',
      is_read: false,
      route: '/komunitas'
    },
    {
      id: 4,
      type: 'ORDER',
      title: 'Produk Berhasil Diterbitkan di Marketplace',
      message: 'Penawaran "Tomat Merah Hidroponik Grade A" kini sudah tayang untuk pembeli.',
      time: 'Kemarin',
      is_read: true,
      route: '/marketplace'
    }
  ]);

  unreadCount = computed(() => this.notifications().filter(n => !n.is_read).length);

  filteredNotifications = computed(() => {
    const filter = this.activeFilter();
    return this.notifications().filter(item => {
      if (filter === 'SEMUA') return true;
      if (filter === 'UNREAD') return !item.is_read;
      return item.type === filter;
    });
  });

  openNotification(item: NotificationItem) {
    this.notifications.update(list =>
      list.map(n => (n.id === item.id ? { ...n, is_read: true } : n))
    );
    this.router.navigate([item.route]);
  }

  markAllAsRead() {
    this.notifications.update(list => list.map(n => ({ ...n, is_read: true })));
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