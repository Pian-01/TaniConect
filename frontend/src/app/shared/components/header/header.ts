import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, NavigationEnd } from '@angular/router';
import { filter, map, startWith } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../services/auth';
import { NotificationService } from '../../../core/services/notification';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {
  authService = inject(AuthService);
  notificationService = inject(NotificationService);
  private router = inject(Router);

  private routeTitles: Record<string, string> = {
    '/beranda': 'Beranda',
    '/marketplace': 'Marketplace',
    '/komunitas': 'Komunitas',
    '/harga-komoditas': 'Harga Komoditas',
    '/chat': 'Chat',
    '/notifikasi': 'Notifikasi',
    '/profil': 'Profil Saya',
    '/pengaturan': 'Pengaturan',
    '/bantuan': 'Bantuan'
  };

  pageTitle = toSignal(
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd),
      startWith(null),
      map(() => {
        const currentPath = this.router.url.split('?')[0];
        return this.routeTitles[currentPath] || 'Beranda';
      })
    ),
    { initialValue: 'Beranda' }
  );
}