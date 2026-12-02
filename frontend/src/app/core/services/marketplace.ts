import { Injectable, signal, computed } from '@angular/core';
import { Category, Commodity, Listing } from '../../models/marketplace.model';

@Injectable({
  providedIn: 'root'
})
export class MarketplaceService {
  // 1. Master Data Categories (tabel categories)
  private _categories = signal<Category[]>([
    { id: 1, name: 'Sayuran', slug: 'sayuran' },
    { id: 2, name: 'Buah-buahan', slug: 'buah-buahan' },
    { id: 3, name: 'Padi & Palawija', slug: 'padi-palawija' },
    { id: 4, name: 'Rempah & Bumbu', slug: 'rempah-bumbu' },
    { id: 5, name: 'Pupuk & Sarana Tani', slug: 'pupuk-sarana' }
  ]);

  // 2. Master Data Commodities (tabel commodities)
  private _commodities = signal<Commodity[]>([
    { id: 1, category_id: 1, name: 'Cabai Merah Keriting', unit: 'kg' },
    { id: 2, category_id: 1, name: 'Tomat Segar', unit: 'kg' },
    { id: 3, category_id: 3, name: 'Beras Pandan Wangi', unit: 'kg' },
    { id: 4, category_id: 3, name: 'Jagung Pipil Kering', unit: 'kg' },
    { id: 5, category_id: 2, name: 'Jeruk Siam', unit: 'kg' },
    { id: 6, category_id: 4, name: 'Bawang Merah Brebes', unit: 'kg' }
  ]);

  // 3. Data Produk Dijual (tabel listings)
  private _listings = signal<Listing[]>([
    {
      id: 101,
      farmer_id: 1,
      farmer_name: 'Alfian Ishaq',
      district_name: 'Kec. Pujon, Malang',
      commodity_id: 1,
      commodity_name: 'Cabai Merah Keriting',
      category_id: 1,
      category_name: 'Sayuran',
      title: 'Cabai Merah Keriting Segar Baru Petik',
      description: 'Dipetik langsung pagi hari dari kebun dataran tinggi Pujon. Kualitas super, pedas mantap, dan tahan simpan.',
      price: 38000,
      unit: 'kg',
      stock: 150,
      min_order: 2,
      status: 'ACTIVE',
      image_url: 'https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=800&q=80',
      created_at: '2026-12-01'
    },
    {
      id: 102,
      farmer_id: 2,
      farmer_name: 'Siti Aminah',
      district_name: 'Kec. Kepanjen, Malang',
      commodity_id: 3,
      commodity_name: 'Beras Pandan Wangi',
      category_id: 3,
      category_name: 'Padi & Palawija',
      title: 'Beras Organik Pandan Wangi Pulen (5kg / Karung)',
      description: 'Beras putih organik tanpa pemutih dan pengawet, hasil panen musim ini dengan aroma wangi alami.',
      price: 14500,
      unit: 'kg',
      stock: 500,
      min_order: 5,
      status: 'ACTIVE',
      image_url: 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=800&q=80',
      created_at: '2026-12-01'
    },
    {
      id: 103,
      farmer_id: 3,
      farmer_name: 'Budi Santoso',
      district_name: 'Kec. Dau, Malang',
      commodity_id: 5,
      commodity_name: 'Jeruk Siam',
      category_id: 2,
      category_name: 'Buah-buahan',
      title: 'Jeruk Siam Manis Matang Pohon',
      description: 'Jeruk segar langsung dari kebun petik jeruk Dau. Rasa manis segar dan kaya vitamin C.',
      price: 16000,
      unit: 'kg',
      stock: 200,
      min_order: 3,
      status: 'ACTIVE',
      image_url: 'https://images.unsplash.com/photo-1611080626919-7cf5a9dbab5b?auto=format&fit=crop&w=800&q=80',
      created_at: '2026-12-02'
    },
    {
      id: 104,
      farmer_id: 1,
      farmer_name: 'Alfian Ishaq',
      district_name: 'Kec. Pujon, Malang',
      commodity_id: 2,
      commodity_name: 'Tomat Segar',
      category_id: 1,
      category_name: 'Sayuran',
      title: 'Tomat Merah Hidroponik Grade A',
      description: 'Tomat berdaging tebal dan segar, bebas residu pestisida kimia berlebih.',
      price: 11000,
      unit: 'kg',
      stock: 120,
      min_order: 2,
      status: 'ACTIVE',
      image_url: 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&w=800&q=80',
      created_at: '2026-12-02'
    }
  ]);

  // State Filter Aktif
  selectedCategoryId = signal<number | null>(null);
  searchQuery = signal<string>('');

  // Readonly Signals
  readonly categories = this._categories.asReadonly();
  readonly commodities = this._commodities.asReadonly();
  readonly listings = this._listings.asReadonly();

  // Computed Signal: Produk terfilter otomatis berdasarkan kategori & pencarian
  readonly filteredListings = computed(() => {
    const catId = this.selectedCategoryId();
    const query = this.searchQuery().toLowerCase().trim();

    return this._listings().filter(item => {
      const matchCategory = catId === null || item.category_id === catId;
      const matchQuery =
        !query ||
        item.title.toLowerCase().includes(query) ||
        item.commodity_name.toLowerCase().includes(query) ||
        item.farmer_name.toLowerCase().includes(query) ||
        item.district_name.toLowerCase().includes(query);

      return matchCategory && matchQuery && item.status === 'ACTIVE';
    });
  });

  // Aksi menambah listing baru (untuk Petani)
  addListing(newListing: Omit<Listing, 'id' | 'created_at' | 'status'>) {
    const nextId = Math.max(0, ...this._listings().map(l => l.id)) + 1;
    const created: Listing = {
      ...newListing,
      id: nextId,
      status: 'ACTIVE',
      created_at: new Date().toISOString().split('T')[0]
    };
    this._listings.update(items => [created, ...items]);
  }
}