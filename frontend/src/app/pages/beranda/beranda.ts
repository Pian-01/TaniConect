import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-beranda',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './beranda.html',
  styleUrl: './beranda.css'
})
export class Beranda {
  private router = inject(Router);

  stats = [
    { value: '12.5K+', title: 'Petani', subtitle: 'Terhubung' },
    { value: '3.8K+', title: 'Produk', subtitle: 'Di marketplace' },
    { value: '1.2K+', title: 'Diskusi', subtitle: 'Di komunitas' },
    { value: 'Rp 4.3K', title: 'Harga', subtitle: 'Pantauan komoditas' }
  ];

  articles = [
    {
      id: 1,
      title: 'Harga cabai hari ini: apa yang berubah?',
      category: 'HARGA KOMODITAS',
      readTime: '4 MENIT',
      imageUrl: '' // Isi path gambar saat foto siap, misal 'assets/cabai.jpg'
    },
    {
      id: 2,
      title: 'Cara menjaga kualitas padi saat musim hujan',
      category: 'BUDIDAYA',
      readTime: '6 MENIT',
      imageUrl: ''
    },
    {
      id: 3,
      title: 'Dari kebun ke pasar: cerita petani Lumajang',
      category: 'KOMUNITAS',
      readTime: '5 MENIT',
      imageUrl: ''
    }
  ];

  mulaiSekarang() {
    this.router.navigate(['/marketplace']);
  }

  bukaArtikel(category: string) {
    if (category === 'HARGA KOMODITAS') {
      this.router.navigate(['/harga-komoditas']);
    } else {
      this.router.navigate(['/komunitas']);
    }
  }
}