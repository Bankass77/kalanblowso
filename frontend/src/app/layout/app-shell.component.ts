import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterOutlet } from '@angular/router';
import { AppMenuComponent } from './app-menu.component';
import { CurrentUser } from '../core/current-user.model';
import { RoleService } from '../core/role.service';
import { RoleConfig } from '../core/role-config';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterOutlet, AppMenuComponent],
  template: `
    <div class="shell">
      <header class="shell__header">
        <button class="menu-toggle" type="button" (click)="menuOpen = !menuOpen" aria-label="Ouvrir le menu">Menu</button>
        <div class="shell__brand">
          <span class="logo" aria-hidden="true">KB</span>
          <div>
            <p class="school">KalanBlow</p>
            <h1 class="title">{{ pageTitle }}</h1>
          </div>
        </div>
        <div class="shell__user" *ngIf="user">
          <label *ngIf="user.children.length > 1" class="child-select">
            <span>Enfant</span>
            <select [ngModel]="selectedLearnerId" (ngModelChange)="selectedLearnerChange.emit($event)" aria-label="Sélectionner un enfant">
              <option *ngFor="let child of user.children" [value]="child.learnerId">
                {{ child.matricule }} ({{ child.actif ? 'actif' : 'inactif' }})
              </option>
            </select>
          </label>
          <div class="identity">
            <span class="email">{{ user.login }}</span>
            <span class="role-badge">{{ roleConfig?.badge }}</span>
          </div>
          <div class="avatar" aria-label="Avatar utilisateur">{{ user.login.charAt(0).toUpperCase() }}</div>
        </div>
      </header>
      <div class="shell__body">
        <app-menu [open]="menuOpen" (close)="menuOpen = false"></app-menu>
        <main class="shell__content">
          <router-outlet></router-outlet>
        </main>
      </div>
    </div>
  `,
  styles: [`
    .shell__header { display:flex; gap:16px; align-items:center; justify-content:space-between; padding:12px 16px; border-bottom:1px solid #d9d9d9; background:#fff; }
    .shell__brand { display:flex; gap:12px; align-items:center; }
    .logo { width:44px; height:44px; border-radius:8px; background:#1f5eff; color:#fff; display:grid; place-items:center; font-weight:700; }
    .school { margin:0; font-size:0.9rem; color:#444; }
    .title { margin:0; font-size:1.2rem; }
    .shell__user { display:flex; gap:12px; align-items:center; }
    .child-select { display:flex; flex-direction:column; font-size:0.9rem; }
    .child-select select { min-height:44px; }
    .identity { display:flex; flex-direction:column; gap:2px; }
    .email { font-size:0.9rem; color:#444; }
    .role-badge { font-size:0.75rem; background:#eef4ff; color:#1f5eff; padding:2px 8px; border-radius:12px; font-weight:600; }
    .avatar { width:44px; height:44px; border-radius:50%; background:#eee; display:grid; place-items:center; font-weight:700; }
    .shell__body { display:grid; grid-template-columns: 260px 1fr; min-height: calc(100vh - 73px); }
    .shell__content { padding:16px; }
    .menu-toggle { display:none; min-width:44px; min-height:44px; }
    @media (max-width: 1023px) {
      .shell__body { grid-template-columns: 1fr; }
      .menu-toggle { display:inline-block; }
    }
  `]
})
export class AppShellComponent {
  @Input() user: CurrentUser | null = null;
  @Input() selectedLearnerId: string | null = null;
  @Output() selectedLearnerChange = new EventEmitter<string>();
  menuOpen = false;

  private readonly roleService = inject(RoleService);

  get roleConfig(): RoleConfig | null {
    return this.user ? this.roleService.getConfig(this.user.role) : null;
  }

  get pageTitle(): string {
    return this.roleConfig?.title ?? 'Accueil';
  }
}
