import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarketplaceService } from '../../core/services/marketplace';
import { AuthService } from '../../services/auth';
import { CommodityPrice } from '../../models/marketplace.model';

@Component({
  selector: 'app-harga-komoditas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './harga-komoditas.html',
  styleUrl: './harga-komoditas.css'
})
export class HargaKomoditas {
  marketplaceService = inject(MarketplaceService);
  authService = inject(AuthService);

  showPriceModal = signal(false);

  formCommodityId = 1;
  formRegionName = 'Pasar Baru Lumajang, Jawa Timur';
  formPrice: number | null = null;
  formPreviousPrice: number | null = null;
  formSource = 'Laporan Petani Lokal';

  commodities = this.marketplaceService.commodities;
  categories = this.marketplaceService.categories;
  prices = this.marketplaceService.filteredCommodityPrices;
  regions = this.marketplaceService.availableRegions;

  isFarmer = computed(() => this.authService.activeRole() === 'FARMER');

  topGainer = computed(() => {
    const list = this.marketplaceService.commodityPrices();
    if (!list.length) return null;
    return [...list].sort((a, b) => this.getPercentChange(b) - this.getPercentChange(a))[0];
  });

  topDropper = computed(() => {
    const list = this.marketplaceService.commodityPrices();
    if (!list.length) return null;
    return [...list].sort((a, b) => this.getPercentChange(a) - this.getPercentChange(b))[0];
  });

  getDiff(item: CommodityPrice): number {
    return item.price - item.previous_price;
  }

  getPercentChange(item: CommodityPrice): number {
    if (!item.previous_price) return 0;
    return ((item.price - item.previous_price) / item.previous_price) * 100;
  }

  submitNewPrice() {
    if (!this.formPrice || !this.formRegionName.trim()) {
      alert('Mohon lengkapi komoditas, wilayah pasar, dan harga hari ini.');
      return;
    }

    const comm = this.commodities().find(c => c.id === Number(this.formCommodityId));
    const cat = this.categories().find(c => c.id === comm?.category_id);

    this.marketplaceService.addCommodityPrice({
      commodity_id: comm?.id || 1,
      commodity_name: comm?.name || 'Komoditas Pertanian',
      category_id: cat?.id || 1,
      category_name: cat?.name || 'Sayuran',
      unit: comm?.unit || 'kg',
      region_name: this.formRegionName.trim(),
      price: Number(this.formPrice),
      previous_price: Number(this.formPreviousPrice) || Number(this.formPrice),
      recorded_date: new Date().toISOString().split('T')[0],
      source: this.formSource.trim() || 'Laporan Petani'
    });

    this.showPriceModal.set(false);
    this.formPrice = null;
    this.formPreviousPrice = null;
  }
}