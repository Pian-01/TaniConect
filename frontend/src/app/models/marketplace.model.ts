export interface Category {
  id: number;
  name: string;
  slug: string;
}

export interface Commodity {
  id: number;
  category_id: number;
  name: string;
  unit: string; // contoh: 'kg', 'ikat', 'karung', 'liter'
}

export interface ListingMedia {
  id: number;
  listing_id: number;
  media_url: string;
  is_primary: boolean;
}

export type ListingStatus = 'ACTIVE' | 'SOLD_OUT' | 'INACTIVE';

export interface Listing {
  id: number;
  farmer_id: number;
  farmer_name: string;       // Denormalisasi untuk tampilan kartu UI
  district_name: string;     // Lokasi kecamatan petani
  commodity_id: number;
  commodity_name: string;
  category_id: number;
  category_name: string;
  title: string;
  description: string;
  price: number;
  unit: string;
  stock: number;
  min_order: number;
  status: ListingStatus;
  image_url: string;         // Mengambil primary media_url
  created_at: string;
}

export interface CommodityPrice {
  id: number;
  commodity_id: number;
  commodity_name: string;
  district_name: string;
  unit: string;
  min_price: number;
  max_price: number;
  avg_price: number;
  trend: 'UP' | 'DOWN' | 'STABLE';
  recorded_at: string;
}