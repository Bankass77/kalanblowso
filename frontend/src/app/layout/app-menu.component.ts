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
    <nav class="app-menu" [class.app-menu--open]="open" aria-label="Menu principal" *ngIf="menuItems.length > 0">
      <button class="app-menu__close" type="button" (click)="close.emit()" aria-label="Fermer le menu">Fermer</button>
      <ul>
        <li *ngFor="let item of menuItems">
          <a [routerLink]="item.path"
             routerLinkActive="active"
             [routerLinkActiveOptions]="{ exact: item.path === '/' }"
             (click)="close.emit()">{{ item.label }}</a>
        </li>
      </ul>
    </nav>
  `,
  styles: [`
    .app-menu ul { list-style: none; margin: 0; padding: 0; display: grid; gap: 4px; }
    .app-menu a { display: block; padding: 10px 12px; min-height: 44px; color: #1a1a1a; text-decoration: none; border-radius: 8px; font-size: 14px; }
    .app-menu a.active { background: #e8f0ff; color: #1f5eff; font-weight: 700; }
    .app-menu__close { display: none; }
    .empty { margin: 12px 0 0; color: #666; font-size: 14px; }
    @media (max-width: 800px) {
      .app-menu { display: none; position: fixed; top: 68px; left: 0; bottom: 0; width: min(280px, 85vw); background: #fff; border-right: 1px solid #e5e7eb; padding: 16px; overflow-y: auto; z-index: 10; }
      .app-menu.app-menu--open { display: block; }
      .app-menu__close { display: inline-flex; align-items: center; min-height: 44px; margin-bottom: 12px; padding: 8px 12px; background: #eef2f7; border: none; border-radius: 8px; cursor: pointer; }
    }
  `]
})
export class AppMenuComponent {
  @Input() open = false;
  @Output() close = new EventEmitter<void>();

  private readonly roleService = inject(RoleService);

  get menuItems(): MenuItem[] {
    const config = this.roleService.getConfig(this.roleService.currentRole);
    return config?.menu ?? [];
  }
}
