import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-beranda',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './beranda.html',
  styleUrl: './beranda.css',
})
export class Beranda {
  constructor(private router: Router) {}

  mulaiSekarang() {
    this.router.navigate(['/marketplace']);
  }


  bukaDetailBerita(id: number, judul: string) {
    this.router.navigate(['/komunitas'], { queryParams: { postId: id } });
  }
}