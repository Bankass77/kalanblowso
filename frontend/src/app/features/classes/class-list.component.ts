import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-class-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page">
      <h2>Classes et matières</h2>
      <p class="muted" *ngIf="isAdmin">Gérez les classes, matières et inscriptions.</p>
      <p class="muted" *ngIf="!isAdmin">Consultez vos classes.</p>
      <div class="card">
        <p class="empty">Aucune classe à afficher pour le moment.</p>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px}
    .empty{margin:0;color:#666}
  `]
})
export class ClassListComponent {
  private readonly roleService = inject(RoleService);
  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }
}
