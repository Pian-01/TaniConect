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
  farmer_name: string;       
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
  category_id: number;
  category_name: string;
  unit: string;
  region_name: string;
  price: number;
  previous_price: number;
  recorded_date: string;
  source: string;
}

export interface Order {
  id: number;
  order_code: string;
  buyer_id: number;
  buyer_name: string;
  farmer_id: number;
  farmer_name: string;
  listing_id: number;
  listing_title: string;
  unit: string;
  quantity: number;
  unit_price: number;
  total_price: number;
  delivery_method: 'PICKUP' | 'DELIVERY';
  shipping_address: string;
  notes?: string;
  status: 'PENDING' | 'CONFIRMED' | 'DELIVERED' | 'COMPLETED';
  created_at: string;
}