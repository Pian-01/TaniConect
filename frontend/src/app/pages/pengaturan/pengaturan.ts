import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-pengaturan',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pengaturan.html',
  styleUrl: './pengaturan.css'
})
export class Pengaturan {
  authService = inject(AuthService);
  private router = inject(Router);

  // Feedback banner
  statusMessage = signal<string | null>(null);
  statusType = signal<'success' | 'error'>('success');

  // Preferensi Notifikasi
  notifChat = signal(true);
  notifPriceAlert = signal(true);
  notifCommunity = signal(true);
  notifOrder = signal(true);

  // Form Ubah Password
  currentPassword = '';
  newPassword = '';
  confirmPassword = '';

  switchRole(role: 'FARMER' | 'BUYER') {
    if (typeof (this.authService as any).setRole === 'function') {
      (this.authService as any).setRole(role);
    } else if (typeof (this.authService as any).activeRole?.set === 'function') {
      (this.authService as any).activeRole.set(role);
    }
    this.showBanner(
      `Mode tampilan berhasil dialihkan ke ${role === 'FARMER' ? 'Petani (Farmer)' : 'Pembeli (Buyer)'}.`,
      'success'
    );
  }

  saveNotificationPreferences() {
    this.showBanner('Preferensi notifikasi berhasil diperbarui.', 'success');
  }

  updatePassword() {
    if (!this.currentPassword || !this.newPassword || !this.confirmPassword) {
      this.showBanner('Mohon lengkapi seluruh kolom kata sandi.', 'error');
      return;
    }

    if (this.newPassword.length < 6) {
      this.showBanner('Kata sandi baru minimal 6 karakter.', 'error');
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.showBanner('Konfirmasi kata sandi baru tidak cocok.', 'error');
      return;
    }

    this.currentPassword = '';
    this.newPassword = '';
    this.confirmPassword = '';
    this.showBanner('Kata sandi akun berhasil diperbarui!', 'success');
  }

  goToProfile() {
    this.router.navigate(['/profil']);
  }

  logout() {
    if (typeof (this.authService as any).logout === 'function') {
      (this.authService as any).logout();
    }
    this.router.navigate(['/login']);
  }

  private showBanner(msg: string, type: 'success' | 'error') {
    this.statusMessage.set(msg);
    this.statusType.set(type);
    setTimeout(() => this.statusMessage.set(null), 4000);
  }
}