import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { RoleService } from '../core/role.service';
import { MenuItem } from '../core/role-config';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  template: `
    <nav class="app-menu" [class.app-menu--open]="open" aria-label="Menu principal">
      <button class="app-menu__close" type="button" (click)="close.emit()" aria-label="Fermer le menu">Fermer</button>
      <ul>
        <li *ngFor="let item of menuItems" [class.active]="isActive(item.path)">
          <a [routerLink]="item.path" routerLinkActive="active" (click)="close.emit()">{{ item.label }}</a>
        </li>
      </ul>
    </nav>
  `,
  styles: [`
    .app-menu ul { list-style: none; margin: 0; padding: 0; display: grid; gap: 4px; }
    .app-menu a { display: block; padding: 8px 12px; min-height: 44px; color: #1a1a1a; text-decoration: none; font-size: 0.9rem; }
    .app-menu a.active { background: #eef4ff; color: #1f5eff; border-radius: 6px; font-weight: 600; }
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

  private readonly roleService = inject(RoleService);

  get menuItems(): MenuItem[] {
    return this.roleService.currentRole ? this.roleService.getConfig(this.roleService.currentRole)?.menu ?? [] : [];
  }

  isActive(path: string): boolean {
    return path === '/';
  }
}
