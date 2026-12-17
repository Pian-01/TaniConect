import { Injectable, signal, computed, effect } from '@angular/core';

export interface NotificationItem {
  id: number;
  type: 'ORDER' | 'PRICE' | 'COMMUNITY' | 'CHAT';
  title: string;
  message: string;
  time: string;
  is_read: boolean;
  route: string;
}

const READ_KEY = 'taniconnect_notif_read';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private _notifications = signal<NotificationItem[]>([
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

  readonly notifications = this._notifications.asReadonly();

  // Jumlah notifikasi yang belum dibaca (dipakai sidebar, header, dan halaman Notifikasi)
  readonly unreadCount = computed(() => this._notifications().filter(n => !n.is_read).length);

  constructor() {
    this.restoreFromStorage();

    // Simpan otomatis daftar notifikasi yang sudah dibaca
    effect(() => {
      const readIds = this._notifications().filter(n => n.is_read).map(n => n.id);
      if (typeof localStorage === 'undefined') return;
      try {
        localStorage.setItem(READ_KEY, JSON.stringify(readIds));
      } catch {
        console.warn('Status notifikasi tidak bisa disimpan di browser.');
      }
    });
  }

  private restoreFromStorage(): void {
    if (typeof localStorage === 'undefined') return;
    try {
      const saved = JSON.parse(localStorage.getItem(READ_KEY) ?? '[]') as number[];
      if (saved.length === 0) return;
      const readIds = new Set(saved);
      this._notifications.update(list =>
        list.map(n => (readIds.has(n.id) ? { ...n, is_read: true } : n))
      );
    } catch {
      // data rusak: abaikan dan pakai data awal
    }
  }

  markAsRead(id: number): void {
    this._notifications.update(list =>
      list.map(n => (n.id === id ? { ...n, is_read: true } : n))
    );
  }

  markAllAsRead(): void {
    this._notifications.update(list => list.map(n => ({ ...n, is_read: true })));
  }
}