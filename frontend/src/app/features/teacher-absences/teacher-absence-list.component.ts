import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TeacherAbsenceService, TeacherAbsenceView } from './teacher-absence.service';
import { RoleService } from '../../core/role.service';

@Component({
  selector: 'app-teacher-absence-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './teacher-absence-list.component.html',
  styleUrl: './teacher-absence-list.component.scss'
})

export class TeacherAbsenceListComponent implements OnInit {
  private readonly service = inject(TeacherAbsenceService);
  private readonly roleService = inject(RoleService);
  private readonly fb = inject(FormBuilder);
  items: TeacherAbsenceView[] = [];
  success = ''; error = '';
  form = this.fb.group({ teacherId: ['', Validators.required], startDate: ['', Validators.required], endDate: ['', Validators.required], reason: [''] });

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }
  get canDeclare() { return this.isAdmin || this.roleService.currentRole === 'ENSEIGNANT'; }

  ngOnInit() { this.load(); }
  load() { if (!this.isAdmin) { this.items = []; return; } this.service.listAll().subscribe({ next: v => this.items = v, error: () => this.error = 'Chargement impossible.' }); }
  declare() {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    this.service.declare({ teacherId: v.teacherId!, startDate: v.startDate!, endDate: v.endDate!, reason: v.reason || '' }).subscribe({
      next: () => { this.success = 'Absence déclarée.'; this.error=''; this.form.reset(); this.load(); },
      error: () => { this.error = 'Échec de la déclaration.'; this.success=''; }
    });
  }
  setStatus(a: TeacherAbsenceView, status: string) { this.service.updateStatus(a.id, status).subscribe({ next: () => this.load(), error: () => this.error = 'Échec.' }); }
  remove(a: TeacherAbsenceView) { if (!confirm('Supprimer cette absence ?')) return; this.service.remove(a.id).subscribe({ next: () => this.load(), error: () => this.error = 'Suppression impossible.' }); }
  shortId(value: string | null | undefined): string { if (!value) return ''; return value.length > 8 ? `${value.slice(0, 8)}…` : value; }
}
