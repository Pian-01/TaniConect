import { Routes } from '@angular/router';
import { Beranda } from './pages/beranda/beranda';
import { Marketplace } from './pages/marketplace/marketplace';
import { Komunitas } from './pages/komunitas/komunitas';
import { HargaKomoditas } from './pages/harga-komoditas/harga-komoditas';
import { Chat } from './pages/chat/chat';
import { Notifikasi } from './pages/notifikasi/notifikasi';
import { Pengaturan } from './pages/pengaturan/pengaturan';
import { Bantuan } from './pages/bantuan/bantuan';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';

export const routes: Routes = [
  { path: '', redirectTo: 'beranda', pathMatch: 'full' },
  { path: 'beranda', component: Beranda },
  { path: 'marketplace', component: Marketplace }, 
  { path: 'komunitas', component: Komunitas },
  { path: 'harga-komoditas', component: HargaKomoditas },
  { path: 'chat', component: Chat },
  { path: 'notifikasi', component: Notifikasi },
  { path: 'pengaturan', component: Pengaturan },
  { path: 'bantuan', component: Bantuan },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  {path: 'profil', loadComponent: () => import('./pages/profil/profil').then(m => m.Profil)},
];