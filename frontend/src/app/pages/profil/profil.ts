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

  // Form Data Akun & Profil Petani (nilai awal diambil dari authService)
  fullName = signal(this.authService.currentUser()?.name ?? 'Alfian Ishaq');
  username = signal(this.authService.currentUser()?.username ?? 'alfian_ishaq');
  email = signal(this.authService.currentUser()?.email ?? 'alfian.ishaq@taniconnect.id');
  phone = signal(this.authService.currentUser()?.phone ?? '0812-3456-7890');
  bio = signal(
    this.authService.currentUser()?.farmer_profile?.bio ??
      'Berbagi kabar dari kebun dan catatan untuk musim tanam berikutnya.'
  );

  farmName = signal(this.authService.currentUser()?.farmer_profile?.farm_name ?? 'Kebun Subur Makmur');
  districtName = signal('Lumajang, Jawa Timur');
  farmAddress = signal(
    this.authService.currentUser()?.farmer_profile?.address ??
      'Jl. Raya Senduro No. 45, Lumajang, Jawa Timur'
  );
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

    // Simpan ke authService supaya sidebar & header ikut berubah
    this.authService.updateUserAccount({
      name: this.fullName().trim(),
      username: this.username().trim(),
      email: this.email().trim(),
      phone: this.phone().trim()
    });

    this.authService.updateFarmerProfile({
      farm_name: this.farmName().trim(),
      address: this.farmAddress().trim(),
      bio: this.bio().trim()
    });

    this.isEditing.set(false);
    this.saveSuccess.set(true);
    setTimeout(() => this.saveSuccess.set(false), 4000);
  }

  // Dipanggil saat pengguna memilih file foto (avatar atau sampul)
  async onPickPhoto(event: Event, target: 'avatar' | 'cover') {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    if (!file.type.startsWith('image/')) {
      alert('File harus berupa gambar (JPG, PNG, atau WebP).');
      input.value = '';
      return;
    }
    if (file.size > 8 * 1024 * 1024) {
      alert('Ukuran gambar maksimal 8 MB.');
      input.value = '';
      return;
    }

    try {
      const dataUrl = await this.resizeImage(file, target === 'avatar' ? 320 : 1400);
      if (target === 'avatar') {
        this.authService.setAvatar(dataUrl);
      } else {
        this.authService.setCover(dataUrl);
      }
    } catch {
      alert('Gambar tidak bisa dibaca. Coba pilih file lain.');
    }
    input.value = '';
  }

  // Mengecilkan gambar supaya hemat penyimpanan browser
  private resizeImage(file: File, maxSize: number): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(reader.error);
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error('Gambar tidak valid'));
        img.onload = () => {
          const scale = Math.min(1, maxSize / Math.max(img.width, img.height));
          const canvas = document.createElement('canvas');
          canvas.width = Math.round(img.width * scale);
          canvas.height = Math.round(img.height * scale);
          const ctx = canvas.getContext('2d');
          if (!ctx) {
            reject(new Error('Canvas tidak tersedia'));
            return;
          }
          ctx.fillStyle = '#ffffff';
          ctx.fillRect(0, 0, canvas.width, canvas.height);
          ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
          resolve(canvas.toDataURL('image/jpeg', 0.85));
        };
        img.src = reader.result as string;
      };
      reader.readAsDataURL(file);
    });
  }

  navigateTo(route: string) {
    this.router.navigate([route]);
  }
}