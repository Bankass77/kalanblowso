import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <nav class="app-menu" [class.app-menu--open]="open" aria-label="Menu principal">
      <button class="app-menu__close" type="button" (click)="close.emit()" aria-label="Fermer le menu">Fermer</button>
      <ul>
        <li *ngFor="let item of items"><a [routerLink]="item.path" (click)="close.emit()">{{ item.label }}</a></li>
      </ul>
    </nav>
  `,
  styles: [`
    .app-menu ul { list-style: none; margin: 0; padding: 0; display: grid; gap: 8px; }
    .app-menu a { display: block; padding: 10px 8px; min-height: 44px; color: #1a1a1a; text-decoration: none; }
    .app-menu__close { display: none; min-height: 44px; margin-bottom: 8px; }
    @media (max-width: 1023px) {
      .app-menu { display: none; position: fixed; inset: 0 auto 0 0; width: 280px; background: #fff; border-right: 1px solid #d9d9d9; padding: 16px; z-index: 20; }
      .app-menu--open { display: block; }
      .app-menu__close { display: inline-block; }
    }
  `]
})
export class AppMenuComponent {
  @Input() open = false;
  @Output() close = new EventEmitter<void>();
  readonly items = [
    { label: 'Mes données', path: '/' },
    { label: 'Cahier de textes', path: '/' },
    { label: 'Notes', path: '/' },
    { label: 'Compétences', path: '/' },
    { label: 'Résultats', path: '/' },
    { label: 'Vie scolaire', path: '/' },
    { label: 'Stage', path: '/' },
    { label: 'Communication', path: '/' },
  ];
}
