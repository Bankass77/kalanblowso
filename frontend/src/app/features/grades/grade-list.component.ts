import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-grade-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page">
      <h2>Notes et évaluations</h2>
      <p class="muted">Consultez les notes, moyennes et évaluations selon votre profil.</p>
      <div class="card">
        <p *ngIf="canManage">Vous pouvez saisir et gérer les notes de vos classes.</p>
        <p *ngIf="!canManage">Vos notes et évaluations s'afficheront ici.</p>
        <p class="empty">Aucune note disponible pour le moment.</p>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2{margin:0;color:#1f5eff} .muted{margin:0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px}
    .empty{margin:8px 0 0;color:#666}
  `]
})
export class GradeListComponent {
  private readonly roleService = inject(RoleService);
  get canManage() { return this.roleService.hasPermission(this.roleService.currentRole, 'grades:create'); }
}
