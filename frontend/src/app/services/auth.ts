import { Injectable, signal, computed, effect } from '@angular/core';
import { District, FarmerProfile, RoleName, User } from '../models/user.model';

const USER_KEY = 'taniconnect_user';
const PHOTO_KEY = 'taniconnect_photos';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  // Data wilayah administratif awal (Tabel 2.4: districts)
  readonly districts = signal<District[]>([
    {
      id: 1,
      name: 'Senduro',
      city: 'Kabupaten Lumajang',
      province: 'Jawa Timur',
      created_at: '2026-01-01T00:00:00Z',
    },
    {
      id: 2,
      name: 'Pasirian',
      city: 'Kabupaten Lumajang',
      province: 'Jawa Timur',
      created_at: '2026-01-01T00:00:00Z',
    },
    {
      id: 3,
      name: 'Sumbersari',
      city: 'Kabupaten Jember',
      province: 'Jawa Timur',
      created_at: '2026-01-01T00:00:00Z',
    },
  ]);

  // State pengguna aktif saat ini (Tabel 2.1: users + 2.5: farmer_profiles)
  private readonly _currentUser = signal<User | null>({
    id: 1,
    username: 'alfian_ishaq',
    name: 'Alfian Ishaq',
    email: 'alfian.ishaq@taniconnect.id',
    phone: '081234567890',
    status: 'ACTIVE',
    roles: ['FARMER', 'BUYER'],
    farmer_profile: {
      id: 101,
      user_id: 1,
      district_id: 1,
      farm_name: 'Kebun Subur Makmur',
      address: 'Jl. Raya Senduro No. 45, Lumajang',
      bio: 'Petani hortikultura dan palawija fokus pada kualitas panen organik.',
      verification_status: 'VERIFIED',
      created_at: '2026-02-10T08:00:00Z',
      updated_at: '2026-11-20T10:30:00Z',
    },
    created_at: '2026-02-10T08:00:00Z',
    updated_at: '2026-11-20T10:30:00Z',
  });

  // Foto profil & sampul (disimpan sebagai data URL)
  readonly avatarUrl = signal<string | null>(null);
  readonly coverUrl = signal<string | null>(null);

  // Mode role aktif di UI untuk memudahkan pengujian tampilan Petani vs Pembeli
  readonly activeRole = signal<RoleName>('FARMER');

  // Computed signals untuk dibaca oleh Header, Sidebar, dan halaman lain
  readonly currentUser = this._currentUser.asReadonly();
  readonly isLoggedIn = computed(() => this._currentUser() !== null);
  readonly isFarmer = computed(() => this.activeRole() === 'FARMER');
  readonly isBuyer = computed(() => this.activeRole() === 'BUYER');

  // Mengambil inisial nama untuk avatar placeholder (misal: "Alfian Ishaq" -> "AI")
  readonly userInitials = computed(() => {
    const name = this._currentUser()?.name || 'U';
    return name
      .split(' ')
      .map((part) => part[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  });

  constructor() {
    this.restoreFromStorage();

    // Simpan otomatis setiap kali data akun berubah
    effect(() => {
      const user = this._currentUser();
      if (typeof localStorage === 'undefined') return;
      try {
        if (user) {
          localStorage.setItem(USER_KEY, JSON.stringify(user));
        } else {
          localStorage.removeItem(USER_KEY);
        }
      } catch {
        console.warn('Data akun tidak bisa disimpan di browser.');
      }
    });

    // Simpan otomatis setiap kali foto berubah
    effect(() => {
      const photos = { avatar: this.avatarUrl(), cover: this.coverUrl() };
      if (typeof localStorage === 'undefined') return;
      try {
        localStorage.setItem(PHOTO_KEY, JSON.stringify(photos));
      } catch {
        console.warn('Foto tidak bisa disimpan di browser (penyimpanan penuh).');
      }
    });
  }

  private restoreFromStorage(): void {
    if (typeof localStorage === 'undefined') return;
    try {
      const savedUser = localStorage.getItem(USER_KEY);
      if (savedUser) {
        this._currentUser.set(JSON.parse(savedUser));
      }
      const savedPhotos = localStorage.getItem(PHOTO_KEY);
      if (savedPhotos) {
        const { avatar, cover } = JSON.parse(savedPhotos);
        this.avatarUrl.set(avatar ?? null);
        this.coverUrl.set(cover ?? null);
      }
    } catch {
      // data rusak: abaikan dan pakai data awal
    }
  }

  // Ganti role aktif sementara di tampilan (FARMER <-> BUYER)
  switchActiveRole(role: RoleName): void {
    const user = this._currentUser();
    if (user && user.roles.includes(role)) {
      this.activeRole.set(role);
    }
  }

  // Foto profil & sampul
  setAvatar(dataUrl: string | null): void {
    this.avatarUrl.set(dataUrl);
  }

  setCover(dataUrl: string | null): void {
    this.coverUrl.set(dataUrl);
  }

  // Update data dasar akun (Tabel 2.1: users)
  updateUserAccount(data: Partial<Pick<User, 'name' | 'username' | 'email' | 'phone'>>): void {
    this._currentUser.update((user) => {
      if (!user) return null;
      return {
        ...user,
        ...data,
        updated_at: new Date().toISOString(),
      };
    });
  }

  // Update atau buat profil petani (Tabel 2.5: farmer_profiles)
  updateFarmerProfile(
    profileData: Partial<Pick<FarmerProfile, 'district_id' | 'farm_name' | 'address' | 'bio'>>
  ): void {
    this._currentUser.update((user) => {
      if (!user) return null;
      const now = new Date().toISOString();
      const existingProfile = user.farmer_profile;

      const updatedProfile: FarmerProfile = existingProfile
        ? {
            ...existingProfile,
            ...profileData,
            updated_at: now,
          }
        : {
            id: Date.now(),
            user_id: user.id,
            district_id: profileData.district_id ?? 1,
            farm_name: profileData.farm_name ?? '',
            address: profileData.address ?? '',
            bio: profileData.bio ?? '',
            verification_status: 'PENDING',
            created_at: now,
            updated_at: now,
          };

      const updatedRoles = user.roles.includes('FARMER')
        ? user.roles
        : [...user.roles, 'FARMER' as RoleName];

      return {
        ...user,
        roles: updatedRoles,
        farmer_profile: updatedProfile,
        updated_at: now,
      };
    });
  }

  // Simulasi login
  login(email: string, role: RoleName = 'FARMER'): void {
    this._currentUser.set({
      id: 1,
      username: email.split('@')[0],
      name: 'Alfian Ishaq',
      email,
      phone: '081234567890',
      status: 'ACTIVE',
      roles: ['FARMER', 'BUYER'],
      created_at: new Date().toISOString(),
      updated_at: new Date().toISOString(),
    });
    this.activeRole.set(role);
  }

  // Simulasi register akun baru
  register(payload: {
    name: string;
    username: string;
    email: string;
    phone?: string;
    role: RoleName;
  }): void {
    const now = new Date().toISOString();
    this._currentUser.set({
      id: Date.now(),
      username: payload.username,
      name: payload.name,
      email: payload.email,
      phone: payload.phone,
      status: 'ACTIVE',
      roles: [payload.role],
      created_at: now,
      updated_at: now,
    });
    this.activeRole.set(payload.role);
  }

  // Simulasi logout
  logout(): void {
    this._currentUser.set(null);
  }
}