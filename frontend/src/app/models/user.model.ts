export type RoleName = 'ADMIN' | 'FARMER' | 'BUYER';
export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED';
export type VerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';

// Tabel 2.2: roles
export interface Role {
  id: number;
  name: RoleName;
  description?: string;
  created_at: string;
}

// Tabel 2.3: user_roles
export interface UserRole {
  user_id: number;
  role_id: number;
  assigned_at: string;
}

// Tabel 2.4: districts
export interface District {
  id: number;
  name: string;
  city: string;
  province: string;
  created_at: string;
}

// Tabel 2.5: farmer_profiles
export interface FarmerProfile {
  id: number;
  user_id: number;
  district_id: number;
  district?: District;
  farm_name?: string;
  address?: string;
  bio?: string;
  verification_status: VerificationStatus;
  created_at: string;
  updated_at: string;
}

// Tabel 2.1: users
export interface User {
  id: number;
  username: string;
  name: string;
  email: string;
  phone?: string;
  avatar?: string;
  status: UserStatus;
  roles: RoleName[];
  farmer_profile?: FarmerProfile;
  created_at: string;
  updated_at: string;
}

// Tabel 2.6: user_follows
export interface UserFollow {
  follower_id: number;
  following_id: number;
  created_at: string;
}