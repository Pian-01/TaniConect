import { Injectable, signal, computed } from '@angular/core';
import { District, FarmerProfile, RoleName, User } from '../models/user.model';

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

  // Ganti role aktif sementara di tampilan (FARMER <-> BUYER)
  switchActiveRole(role: RoleName): void {
    const user = this._currentUser();
    if (user && user.roles.includes(role)) {
      this.activeRole.set(role);
    }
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