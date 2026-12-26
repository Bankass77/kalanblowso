import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-unauthorized-page',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="unauthorized">
      <h1>Accès non autorisé</h1>
      <p>Vous n'avez pas les droits nécessaires pour accéder à cette page.</p>
      <button type="button" (click)="goHome()">Retour à l'accueil</button>
    </div>
  `,
  styles: [`
    .unauthorized { text-align: center; padding: 40px; }
    h1 { color: #d32f2f; }
    button { min-height: 44px; padding: 8px 16px; background: #1f5eff; color: white; border: none; border-radius: 6px; cursor: pointer; }
  `]
})
export class UnauthorizedPageComponent {
  constructor(private readonly router: Router) {}

  goHome(): void {
    this.router.navigateByUrl('/');
  }
}
