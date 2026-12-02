import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';
import { RoleName } from '../../models/user.model';

@Component({
  selector: 'app-pengaturan',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pengaturan.html',
  styleUrl: './pengaturan.css',
})
export class Pengaturan implements OnInit {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  // State form Tabel 2.1: users
  name = '';
  username = '';
  email = '';
  phone = '';

  // State form Tabel 2.5: farmer_profiles
  farmName = '';
  districtId = 1;
  address = '';
  bio = '';

  // Notifikasi feedback simpan
  successMessage = signal<string | null>(null);

  ngOnInit(): void {
    const user = this.authService.currentUser();
    if (user) {
      this.name = user.name;
      this.username = user.username;
      this.email = user.email;
      this.phone = user.phone ?? '';

      if (user.farmer_profile) {
        this.farmName = user.farmer_profile.farm_name ?? '';
        this.districtId = user.farmer_profile.district_id;
        this.address = user.farmer_profile.address ?? '';
        this.bio = user.farmer_profile.bio ?? '';
      }
    }
  }

  onSwitchRole(role: RoleName): void {
    this.authService.switchActiveRole(role);
    this.showToast(`Mode tampilan dialihkan ke ${role === 'FARMER' ? 'Petani' : 'Pembeli'}.`);
  }

  saveAccount(): void {
    this.authService.updateUserAccount({
      name: this.name,
      username: this.username,
      email: this.email,
      phone: this.phone,
    });
    this.showToast('Informasi akun berhasil diperbarui!');
  }

  saveFarmerProfile(): void {
    this.authService.updateFarmerProfile({
      farm_name: this.farmName,
      district_id: Number(this.districtId),
      address: this.address,
      bio: this.bio,
    });
    this.showToast('Profil lahan petani berhasil disimpan!');
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  private showToast(msg: string): void {
    this.successMessage.set(msg);
    setTimeout(() => {
      this.successMessage.set(null);
    }, 3000);
  }
}