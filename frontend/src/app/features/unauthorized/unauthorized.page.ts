import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-unauthorized-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './unauthorized.page.html',
  styleUrl: './unauthorized.page.scss'
})

export class UnauthorizedPageComponent {
  constructor(private readonly router: Router) {}

  goHome(): void {
    this.router.navigateByUrl('/');
  }
}
