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
    :host { display: block; background: #fff; border-right: 1px solid #e5e7eb; }
    .app-menu { padding: 10px 8px; }
    .app-menu ul { list-style: none; margin: 0; padding: 0; display: grid; gap: 2px; }
    .app-menu a { display: flex; align-items: center; padding: 8px 10px; min-height: 36px; color: #374151; text-decoration: none; border-radius: 6px; font-size: 13px; line-height: 1.3; }
    .app-menu a:hover { background: #f3f4f6; color: #111827; }
    .app-menu a.active { background: #eff6ff; color: #2563eb; font-weight: 600; }
    .app-menu__close { display: none; }
    @media (max-width: 1023px) {
      .app-menu { display: none; position: fixed; top: 56px; left: 0; bottom: 0; width: min(260px, 85vw); background: #fff; border-right: 1px solid #e5e7eb; padding: 10px 8px; overflow-y: auto; z-index: 10; box-shadow: 4px 0 12px rgba(0,0,0,.06); }
      .app-menu.app-menu--open { display: block; }
      .app-menu__close { display: inline-flex; align-items: center; min-height: 36px; margin-bottom: 8px; padding: 6px 10px; background: #f3f4f6; border: none; border-radius: 6px; cursor: pointer; font-size: 13px; }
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
