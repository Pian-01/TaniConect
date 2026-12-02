import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MarketplaceService } from '../../core/services/marketplace';
import { AuthService } from '../../services/auth';
import { Listing } from '../../models/marketplace.model';

@Component({
  selector: 'app-marketplace',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './marketplace.html',
  styleUrl: './marketplace.css'
})
export class Marketplace  {
  marketplaceService = inject(MarketplaceService);
  authService = inject(AuthService);
  private router = inject(Router);

  // State Modal Jual Produk
  showAddModal = signal(false);

  // Form Input Jual Produk
  newTitle = '';
  newCommodityId = 1;
  newPrice: number | null = null;
  newStock: number | null = null;
  newMinOrder = 1;
  newDescription = '';
  newImageUrl = '';

  // Computed untuk menyaring komoditas berdasarkan kategori (opsional) atau daftar lengkap
  commodities = this.marketplaceService.commodities;
  categories = this.marketplaceService.categories;
  filteredListings = this.marketplaceService.filteredListings;

  // Cek apakah user aktif adalah Petani
  isFarmer = computed(() => this.authService.activeRole() === 'FARMER');

  selectCategory(categoryId: number | null) {
    this.marketplaceService.selectedCategoryId.set(categoryId);
  }

  onSearchChange(value: string) {
    this.marketplaceService.searchQuery.set(value);
  }

  openAddModal() {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    this.showAddModal.set(true);
  }

  closeAddModal() {
    this.showAddModal.set(false);
    this.resetForm();
  }

  submitNewListing() {
    if (!this.newTitle.trim() || !this.newPrice || !this.newStock) {
      alert('Mohon lengkapi nama produk, harga, dan stok.');
      return;
    }

    const selectedCommodity = this.commodities().find(c => c.id === Number(this.newCommodityId));
    const selectedCategory = this.categories().find(cat => cat.id === selectedCommodity?.category_id);
    const currentUser = this.authService.currentUser();

    this.marketplaceService.addListing({
      farmer_id: currentUser?.id || 1,
      farmer_name: currentUser?.name || 'Petani TaniConnect',
      district_name: (currentUser as any)?.district_name || 'Kec. Pujon, Malang',
      commodity_id: selectedCommodity?.id || 1,
      commodity_name: selectedCommodity?.name || 'Komoditas Pertanian',
      category_id: selectedCategory?.id || 1,
      category_name: selectedCategory?.name || 'Sayuran',
      title: this.newTitle.trim(),
      description: this.newDescription.trim() || 'Hasil panen segar langsung dari petani lokal.',
      price: Number(this.newPrice),
      unit: selectedCommodity?.unit || 'kg',
      stock: Number(this.newStock),
      min_order: Number(this.newMinOrder) || 1,
      image_url:
        this.newImageUrl.trim() ||
        'https://images.unsplash.com/photo-1595855759920-86582396756a?auto=format&fit=crop&w=800&q=80'
    });

    this.closeAddModal();
  }

  chatPetani(item: Listing) {
    this.router.navigate(['/chat']);
  }

  beliProduk(item: Listing) {
    alert(`Menambahkan "${item.title}" (Min. order ${item.min_order} ${item.unit}) ke keranjang pesanan.`);
  }

  private resetForm() {
    this.newTitle = '';
    this.newCommodityId = 1;
    this.newPrice = null;
    this.newStock = null;
    this.newMinOrder = 1;
    this.newDescription = '';
    this.newImageUrl = '';
  }
}