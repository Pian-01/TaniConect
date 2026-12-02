import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { RoleName } from '../../models/user.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  selectedRole: RoleName = 'FARMER';
  errorMessage = signal<string | null>(null);

  onLogin(): void {
    if (!this.email.trim() || !this.password.trim()) {
      this.errorMessage.set('Email dan kata sandi wajib diisi.');
      return;
    }

    this.authService.login(this.email.trim(), this.selectedRole);
    this.router.navigate(['/beranda']);
  }
}