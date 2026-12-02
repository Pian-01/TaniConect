import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { RoleName } from '../../models/user.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  name = '';
  username = '';
  email = '';
  phone = '';
  password = '';
  role: RoleName = 'FARMER';
  errorMessage = signal<string | null>(null);

  onRegister(): void {
    if (!this.name.trim() || !this.username.trim() || !this.email.trim() || !this.password.trim()) {
      this.errorMessage.set('Nama lengkap, username, email, dan kata sandi wajib diisi.');
      return;
    }

    this.authService.register({
      name: this.name.trim(),
      username: this.username.trim().toLowerCase(),
      email: this.email.trim(),
      phone: this.phone.trim() || undefined,
      role: this.role,
    });

    this.router.navigate(['/beranda']);
  }
}