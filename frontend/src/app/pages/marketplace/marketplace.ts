import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MarketplaceService } from '../../core/services/marketplace';
import { ChatService } from '../../core/services/chat';
import { AuthService } from '../../services/auth';
import { Listing, Order } from '../../models/marketplace.model';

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

  // Form Tambah Listing Baru
  newCommodityId = 1;
  newTitle = '';
  newDescription = '';
  newPrice = 15000;
  newStock = 50;
  newMinOrder = 1;
  newImageUrl = 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=800&q=80';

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
    this.orderQuantity.set(item.min_order || 1);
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
    const min = item.min_order || 1;
    const next = this.orderQuantity() + delta;
    if (next >= min && next <= item.stock) {
      this.orderQuantity.set(next);
    }
  }

  submitOrder() {
    const item = this.selectedListing();
    if (!item) return;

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

    this.lastCreatedOrder.set(created);
  }

  chatPetani(item: Listing) {
    this.chatService.startChatFromListing(item);
    this.router.navigate(['/chat']);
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
      image_url: this.newImageUrl
    });

    this.newTitle = '';
    this.newDescription = '';
    this.showSellModal.set(false);
  }
}