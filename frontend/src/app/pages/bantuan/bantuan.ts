import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface FaqItem {
  id: number;
  category: string;
  question: string;
  answer: string;
}

@Component({
  selector: 'app-bantuan',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './bantuan.html',
  styleUrl: './bantuan.css'
})
export class Bantuan {
  openFaqId = signal<number | null>(1);
  ticketSubmitted = signal(false);

  ticketCategory = 'Kendala Marketplace';
  ticketSubject = '';
  ticketMessage = '';

  faqs: FaqItem[] = [
    {
      id: 1,
      category: 'Petani & Penjualan',
      question: 'Bagaimana cara memposting hasil panen baru di Marketplace?',
      answer:
        'Buka menu Marketplace di sidebar kiri, lalu klik tombol "+ Jual Produk" di pojok kanan atas. Pastikan peran akun Anda aktif sebagai Petani (dapat diatur di menu Pengaturan).'
    },
    {
      id: 2,
      category: 'Transaksi & Negosiasi',
      question: 'Bagaimana alur negosiasi harga grosir dengan petani?',
      answer:
        'Klik tombol "Chat" pada kartu produk yang diminati. Anda akan langsung terhubung ke ruang obrolan dengan konteks produk tersebut untuk menyepakati harga, jumlah tonase, dan jadwal pengiriman.'
    },
    {
      id: 3,
      category: 'Harga Komoditas',
      question: 'Dari mana sumber data pada halaman Informasi Harga Komoditas?',
      answer:
        'Data harga dihimpun dari Siskaperbapo Jawa Timur, Panel Harga Pangan, serta laporan terverifikasi dari kelompok tani mitra di wilayah Malang Raya.'
    },
    {
      id: 4,
      category: 'Akun & Peran',
      question: 'Bisakah satu akun digunakan sebagai Petani sekaligus Pembeli?',
      answer:
        'Ya. Anda dapat beralih peran aktif antara Petani dan Pembeli kapan saja melalui halaman Pengaturan atau dropdown profil di bagian bawah sidebar.'
    }
  ];

  toggleFaq(id: number) {
    this.openFaqId.update(curr => (curr === id ? null : id));
  }

  submitTicket() {
    if (!this.ticketSubject.trim() || !this.ticketMessage.trim()) {
      alert('Mohon isi subjek dan detail kendala terlebih dahulu.');
      return;
    }
    this.ticketSubmitted.set(true);
    this.ticketSubject = '';
    this.ticketMessage = '';
    setTimeout(() => this.ticketSubmitted.set(false), 5000);
  }
}