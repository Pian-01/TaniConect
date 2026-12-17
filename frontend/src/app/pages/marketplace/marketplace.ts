import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MarketplaceService } from '../../core/services/marketplace';
import { ChatService } from '../../core/services/chat';
import { AuthService } from '../../services/auth';
import { Listing, Order } from '../../models/marketplace.model';

// Gambar pengganti kalau petani tidak mengunggah foto
const PLACEHOLDER_IMG =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 500">
      <defs>
        <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#cfe6d6"/>
          <stop offset="1" stop-color="#8fc9a0"/>
        </linearGradient>
      </defs>
      <rect width="800" height="500" fill="url(#g)"/>
      <g fill="none" stroke="#14532d" stroke-opacity="0.55" stroke-width="10" stroke-linecap="round" stroke-linejoin="round">
        <path d="M400 330C340 300 330 220 400 160C470 220 460 300 400 330Z"/>
        <path d="M400 330V200"/>
      </g>
    </svg>`
  );

@Component({
  selector: 'app-marketplace',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './marketplace.html',
  styleUrl: './marketplace.css'
})
export class Marketplace {
  marketplaceService = inject(MarketplaceService);
  chatService = inject(ChatService);
  authService = inject(AuthService);
  private router = inject(Router);

  // Modal Jual Produk (Petani)
  showSellModal = signal(false);

  // Modal Detail Produk & Checkout
  selectedListing = signal<Listing | null>(null);
  orderQuantity = signal<number>(1);
  deliveryMethod = signal<'PICKUP' | 'DELIVERY'>('DELIVERY');
  shippingAddress = '';
  orderNotes = '';
  lastCreatedOrder = signal<Order | null>(null);

  // Modal Riwayat Pesanan
  showOrdersModal = signal(false);

  // Modal Konfirmasi Hapus Produk
  listingToDelete = signal<Listing | null>(null);

  // Form Tambah Listing Baru
  newCommodityId = 1;
  newTitle = '';
  newDescription = '';
  newPrice = 15000;
  newStock = 50;
  newMinOrder = 1;
  newImageUrl = signal<string | null>(null);

  categories = this.marketplaceService.categories;
  commodities = this.marketplaceService.commodities;
  listings = this.marketplaceService.filteredListings;
  orders = this.marketplaceService.orders;

  // Hitung total belanja otomatis
  checkoutTotal = computed(() => {
    const item = this.selectedListing();
    if (!item) return 0;
    return item.price * this.orderQuantity();
  });

  openCheckout(item: Listing) {
    this.selectedListing.set(item);
    // Kalau stok kurang dari minimal order, pakai stok yang tersisa
    this.orderQuantity.set(Math.min(item.min_order || 1, Math.max(item.stock, 1)));
    this.deliveryMethod.set('DELIVERY');
    this.shippingAddress = 'Jl. Soekarno Hatta No. 9, Lowokwaru, Kota Malang';
    this.orderNotes = '';
    this.lastCreatedOrder.set(null);
  }

  closeCheckout() {
    this.selectedListing.set(null);
    this.lastCreatedOrder.set(null);
  }

  updateQuantity(delta: number) {
    const item = this.selectedListing();
    if (!item) return;
    const min = Math.min(item.min_order || 1, item.stock);
    const next = this.orderQuantity() + delta;
    if (next >= min && next <= item.stock) {
      this.orderQuantity.set(next);
    }
  }

  submitOrder() {
    const item = this.selectedListing();
    if (!item) return;

    // Cek stok terbaru sebelum membuat pesanan
    const fresh = this.marketplaceService.getListing(item.id);
    if (!fresh || fresh.stock < this.orderQuantity()) {
      alert('Stok tidak mencukupi. Kurangi jumlah pesanan atau pilih produk lain.');
      if (fresh) this.selectedListing.set(fresh);
      return;
    }

    if (this.deliveryMethod() === 'DELIVERY' && !this.shippingAddress.trim()) {
      alert('Mohon isi alamat pengiriman terlebih dahulu.');
      return;
    }

    const user = this.authService.currentUser();
    const created = this.marketplaceService.createOrder({
      buyer_id: user?.id || 1,
      buyer_name: user?.name || 'Alfian Ishaq',
      farmer_id: item.farmer_id,
      farmer_name: item.farmer_name,
      listing_id: item.id,
      listing_title: item.title,
      unit: item.unit,
      quantity: this.orderQuantity(),
      unit_price: item.price,
      total_price: this.checkoutTotal(),
      delivery_method: this.deliveryMethod(),
      shipping_address:
        this.deliveryMethod() === 'PICKUP'
          ? `Ambil langsung di kebun (${item.district_name})`
          : this.shippingAddress.trim(),
      notes: this.orderNotes.trim()
    });

    // Segarkan data produk di modal supaya stok yang tampil ikut berkurang
    const updated = this.marketplaceService.getListing(item.id);
    if (updated) this.selectedListing.set(updated);

    this.lastCreatedOrder.set(created);
  }

  chatPetani(item: Listing) {
    this.chatService.startChatFromListing(item);
    this.router.navigate(['/chat']);
  }

  // Dipanggil saat petani memilih foto produk
  async onPickListingPhoto(event: Event) {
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
      this.newImageUrl.set(await this.resizeImage(file, 800));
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
          resolve(canvas.toDataURL('image/jpeg', 0.8));
        };
        img.src = reader.result as string;
      };
      reader.readAsDataURL(file);
    });
  }

  openSellModal() {
    this.showSellModal.set(true);
  }

  closeSellModal() {
    this.showSellModal.set(false);
  }

  submitNewListing() {
    if (!this.newTitle.trim() || this.newPrice <= 0 || this.newStock <= 0) {
      alert('Mohon lengkapi judul, harga, dan stok produk dengan benar.');
      return;
    }

    const selectedComm = this.commodities().find(c => c.id === Number(this.newCommodityId));
    const selectedCat = this.categories().find(c => c.id === selectedComm?.category_id);
    const user = this.authService.currentUser();

    this.marketplaceService.addListing({
      farmer_id: user?.id || 1,
      farmer_name: user?.name || 'Alfian Ishaq',
      district_name: (user as any)?.district_name || 'Kec. Pujon, Malang',
      commodity_id: selectedComm?.id || 1,
      commodity_name: selectedComm?.name || 'Hasil Panen',
      category_id: selectedCat?.id || 1,
      category_name: selectedCat?.name || 'Sayuran',
      title: this.newTitle.trim(),
      description: this.newDescription.trim() || 'Hasil panen segar langsung dari petani mitra.',
      price: Number(this.newPrice),
      unit: selectedComm?.unit || 'kg',
      stock: Number(this.newStock),
      min_order: Number(this.newMinOrder) || 1,
      image_url: this.newImageUrl() ?? PLACEHOLDER_IMG
    });

    // Kosongkan formulir untuk penggunaan berikutnya
    this.newTitle = '';
    this.newDescription = '';
    this.newPrice = 15000;
    this.newStock = 50;
    this.newImageUrl.set(null);
    this.showSellModal.set(false);
  }

  // Hapus produk (khusus pemilik)
  canDelete(item: Listing): boolean {
    const user = this.authService.currentUser();
    return !!user && this.authService.activeRole() === 'FARMER' && item.farmer_id === user.id;
  }

  askDelete(item: Listing, event: Event) {
    event.stopPropagation(); // supaya tidak ikut membuka jendela checkout
    this.listingToDelete.set(item);
  }

  cancelDelete() {
    this.listingToDelete.set(null);
  }

  confirmDelete() {
    const item = this.listingToDelete();
    const user = this.authService.currentUser();
    if (!item || !user) return;

    const ok = this.marketplaceService.removeListing(item.id, user.id);
    if (!ok) {
      alert('Produk ini tidak bisa dihapus karena bukan milik akun Anda.');
    }
    this.listingToDelete.set(null);
  }
}