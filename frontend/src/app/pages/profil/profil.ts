import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';
import { MarketplaceService } from '../../core/services/marketplace';
import { CommunityService } from '../../core/services/community';

@Component({
  selector: 'app-profil',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profil.html',
  styleUrl: './profil.css'
})
export class Profil {
  authService = inject(AuthService);
  marketplaceService = inject(MarketplaceService);
  communityService = inject(CommunityService);
  private router = inject(Router);

  isEditing = signal(false);
  saveSuccess = signal(false);
  activeTab = signal<'POSTINGAN' | 'TRANSAKSI' | 'ULASAN'>('POSTINGAN');

  districts = [
    'Lumajang, Jawa Timur',
    'Kec. Senduro, Lumajang',
    'Kec. Pujon, Malang',
    'Kec. Kepanjen, Malang',
    'Kec. Dau, Malang',
    'Kec. Batu, Kota Batu'
  ];

  // Form Data Akun & Profil Petani
  fullName = signal('Alfian Ishaq');
  username = signal('alfian_ishaq');
  email = signal('alfian.ishaq@taniconnect.id');
  phone = signal('0812-3456-7890');
  bio = signal(
    'Berbagi kabar dari kebun dan catatan untuk musim tanam berikutnya.'
  );

  farmName = signal('Kebun Subur Makmur');
  districtName = signal('Lumajang, Jawa Timur');
  farmAddress = signal('Jl. Raya Senduro No. 45, Lumajang, Jawa Timur');
  farmArea = signal('1.5 Hektar');
  mainCommodities = signal('Cabai Merah Keriting, Tomat Segar, Padi');
  isVerifiedFarmer = signal(true);

  reviews = [
    {
      id: 1,
      reviewer: 'Budi Santoso',
      rating: '5.0',
      date: '2 hari lalu',
      comment: 'Cabai merah keritingnya segar baru petik dan timbangannya pas. Sangat direkomendasikan!'
    },
    {
      id: 2,
      reviewer: 'Sari Wulandari',
      rating: '4.9',
      date: '1 minggu lalu',
      comment: 'Pengemasan rapi dan komunikasi lewat chat sangat responsif.'
    }
  ];

  featuredMenus = [
    {
      title: 'Marketplace',
      desc: 'Jual beli hasil tani langsung.',
      route: '/marketplace'
    },
    {
      title: 'Harga Komoditas',
      desc: 'Pantau harga sebelum menjual.',
      route: '/harga-komoditas'
    },
    {
      title: 'Chat & Video Call',
      desc: 'Bicara langsung dengan mitra.',
      route: '/chat'
    }
  ];

  myListings = computed(() =>
    this.marketplaceService.listings().filter(l => l.farmer_name === this.fullName())
  );

  myOrders = computed(() => this.marketplaceService.orders());

  myPosts = computed(() =>
    this.communityService.posts().filter(p => p.author_name === this.fullName())
  );

  toggleEdit() {
    this.isEditing.update(v => !v);
    this.saveSuccess.set(false);
  }

  saveProfile() {
    if (!this.fullName().trim() || !this.username().trim()) {
      alert('Nama lengkap dan username tidak boleh kosong.');
      return;
    }

    const current = this.authService.currentUser();
    if (current && typeof (this.authService as any).currentUser?.set === 'function') {
      (this.authService as any).currentUser.set({
        ...current,
        name: this.fullName().trim(),
        email: this.email().trim()
      });
    }

    this.isEditing.set(false);
    this.saveSuccess.set(true);
    setTimeout(() => this.saveSuccess.set(false), 4000);
  }

  navigateTo(route: string) {
    this.router.navigate([route]);
  }
}