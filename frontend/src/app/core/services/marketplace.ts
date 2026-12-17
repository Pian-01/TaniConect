import { Injectable, signal, computed, effect } from '@angular/core';
import { Category, Commodity, Listing, CommodityPrice, Order } from '../../models/marketplace.model';

const ADDED_KEY = 'taniconnect_listings_added';
const STOCK_KEY = 'taniconnect_listing_stock';
const ORDERS_KEY = 'taniconnect_orders';
const DELETED_KEY = 'taniconnect_listings_deleted';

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

  // 4. Data Harga Komoditas Harian (tabel commodity_prices)
  private _commodityPrices = signal<CommodityPrice[]>([
    {
      id: 1,
      commodity_id: 1,
      commodity_name: 'Cabai Merah Keriting',
      category_id: 1,
      category_name: 'Sayuran',
      unit: 'kg',
      region_name: 'Pasar Induk Gadang, Malang',
      price: 38000,
      previous_price: 35000,
      recorded_date: '2026-12-03',
      source: 'Siskaperbapo Jatim'
    },
    {
      id: 2,
      commodity_id: 3,
      commodity_name: 'Beras Pandan Wangi',
      category_id: 3,
      category_name: 'Padi & Palawija',
      unit: 'kg',
      region_name: 'Pasar Kepanjen, Malang',
      price: 14500,
      previous_price: 14800,
      recorded_date: '2026-12-03',
      source: 'Panel Harga Pangan'
    },
    {
      id: 3,
      commodity_id: 5,
      commodity_name: 'Jeruk Siam',
      category_id: 2,
      category_name: 'Buah-buahan',
      unit: 'kg',
      region_name: 'Pasar Dau, Malang',
      price: 16000,
      previous_price: 16000,
      recorded_date: '2026-12-03',
      source: 'Laporan Petani'
    },
    {
      id: 4,
      commodity_id: 2,
      commodity_name: 'Tomat Segar',
      category_id: 1,
      category_name: 'Sayuran',
      unit: 'kg',
      region_name: 'Pasar Pujon, Malang',
      price: 11000,
      previous_price: 12500,
      recorded_date: '2026-12-03',
      source: 'Siskaperbapo Jatim'
    },
    {
      id: 5,
      commodity_id: 6,
      commodity_name: 'Bawang Merah Brebes',
      category_id: 4,
      category_name: 'Rempah & Bumbu',
      unit: 'kg',
      region_name: 'Pasar Induk Gadang, Malang',
      price: 32000,
      previous_price: 30000,
      recorded_date: '2026-12-03',
      source: 'Panel Harga Pangan'
    }
  ]);

  // 5. Data Riwayat Pesanan (tabel orders)
  private _orders = signal<Order[]>([]);

  // State Filter Aktif (Marketplace)
  selectedCategoryId = signal<number | null>(null);
  searchQuery = signal<string>('');

  // State Filter Aktif (Harga Komoditas)
  priceRegionFilter = signal<string>('SEMUA');
  priceCategoryFilter = signal<number | null>(null);

  // Readonly Signals
  readonly categories = this._categories.asReadonly();
  readonly commodities = this._commodities.asReadonly();
  readonly listings = this._listings.asReadonly();
  readonly commodityPrices = this._commodityPrices.asReadonly();
  readonly orders = this._orders.asReadonly();

  // ID produk bawaan (bukan buatan pengguna)
  private readonly seedIds = new Set<number>();

  // ID produk bawaan yang sudah dihapus pengguna
  private readonly _deletedSeedIds = signal<number[]>([]);

  constructor() {
    this._listings().forEach(l => this.seedIds.add(l.id));
    this.restoreFromStorage();

    // Simpan otomatis: produk buatan pengguna, stok, dan produk bawaan yang dihapus
    effect(() => {
      const list = this._listings();
      const deleted = this._deletedSeedIds();
      if (typeof localStorage === 'undefined') return;
      try {
        const added = list.filter(l => !this.seedIds.has(l.id));
        const stockMap: Record<string, number> = {};
        list.filter(l => this.seedIds.has(l.id)).forEach(l => (stockMap[l.id] = l.stock));
        localStorage.setItem(ADDED_KEY, JSON.stringify(added));
        localStorage.setItem(STOCK_KEY, JSON.stringify(stockMap));
        localStorage.setItem(DELETED_KEY, JSON.stringify(deleted));
      } catch {
        console.warn('Data produk tidak bisa disimpan di browser (penyimpanan penuh).');
      }
    });

    // Simpan otomatis: riwayat pesanan
    effect(() => {
      const orders = this._orders();
      if (typeof localStorage === 'undefined') return;
      try {
        localStorage.setItem(ORDERS_KEY, JSON.stringify(orders));
      } catch {
        console.warn('Riwayat pesanan tidak bisa disimpan di browser.');
      }
    });
  }

  private restoreFromStorage(): void {
    if (typeof localStorage === 'undefined') return;
    try {
      const added = JSON.parse(localStorage.getItem(ADDED_KEY) ?? '[]') as Listing[];
      const stockMap = JSON.parse(localStorage.getItem(STOCK_KEY) ?? '{}') as Record<string, number>;
      const deletedArr = JSON.parse(localStorage.getItem(DELETED_KEY) ?? '[]') as number[];
      const deleted = new Set(deletedArr);

      this._deletedSeedIds.set(deletedArr);
      this._listings.update(seed =>
        [...added, ...seed]
          .filter(l => !deleted.has(l.id))
          .map(l =>
            this.seedIds.has(l.id) && stockMap[l.id] !== undefined
              ? { ...l, stock: stockMap[l.id] }
              : l
          )
      );

      const orders = JSON.parse(localStorage.getItem(ORDERS_KEY) ?? '[]') as Order[];
      this._orders.set(orders);
    } catch {
      // data rusak: abaikan dan pakai data awal
    }
  }

  // Computed Signal: Produk Marketplace terfilter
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

  // Computed Signal: Daftar Harga Komoditas terfilter
  readonly filteredCommodityPrices = computed(() => {
    const region = this.priceRegionFilter();
    const catId = this.priceCategoryFilter();

    return this._commodityPrices().filter(item => {
      const matchRegion = region === 'SEMUA' || item.region_name === region;
      const matchCat = catId === null || item.category_id === catId;
      return matchRegion && matchCat;
    });
  });

  // Computed Signal: Daftar wilayah pasar unik
  readonly availableRegions = computed(() => {
    const regions = this._commodityPrices().map(p => p.region_name);
    return Array.from(new Set(regions));
  });

  // Mengambil data produk terbaru berdasarkan id
  getListing(id: number): Listing | undefined {
    return this._listings().find(l => l.id === id);
  }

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

  // Hapus produk. Hanya pemilik (farmer_id sama) yang boleh menghapus.
  removeListing(id: number, requesterId: number): boolean {
    const target = this._listings().find(l => l.id === id);
    if (!target || target.farmer_id !== requesterId) return false;

    this._listings.update(items => items.filter(l => l.id !== id));
    if (this.seedIds.has(id)) {
      this._deletedSeedIds.update(ids => (ids.includes(id) ? ids : [...ids, id]));
    }
    return true;
  }

  // Aksi menambah laporan harga komoditas baru
  addCommodityPrice(newPrice: Omit<CommodityPrice, 'id'>) {
    const nextId = Math.max(0, ...this._commodityPrices().map(p => p.id)) + 1;
    const created: CommodityPrice = {
      ...newPrice,
      id: nextId
    };
    this._commodityPrices.update(list => [created, ...list]);
  }

  // Aksi membuat pesanan baru (Checkout) & mengurangi stok produk
  createOrder(orderData: Omit<Order, 'id' | 'order_code' | 'status' | 'created_at'>): Order {
    const nextId = Math.max(0, ...this._orders().map(o => o.id)) + 1;
    const orderCode = `TC-${new Date().getFullYear()}${String(nextId).padStart(4, '0')}`;

    const created: Order = {
      ...orderData,
      id: nextId,
      order_code: orderCode,
      status: 'PENDING',
      created_at: new Date().toISOString().split('T')[0]
    };

    // Simpan ke daftar pesanan
    this._orders.update(list => [created, ...list]);

    // Kurangi stok produk pada listings
    this._listings.update(list =>
      list.map(item =>
        item.id === orderData.listing_id
          ? { ...item, stock: Math.max(0, item.stock - orderData.quantity) }
          : item
      )
    );

    return created;
  }
}