import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RoleService } from '../../core/role.service';

interface GradeRow { eleve: string; matiere: string; evaluation: string; note: string; }

@Component({
  selector: 'app-grade-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './grade-list.component.html',
  styleUrl: './grade-list.component.scss'
})

export class GradeListComponent {
  private readonly roleService = inject(RoleService);
  private readonly fb = inject(FormBuilder);
  message = '';
  formError = '';
  rows: GradeRow[] = [
    { eleve: 'Fanny PARENT', matiere: 'Mathématiques', evaluation: 'Contrôle 1', note: '15/20' },
    { eleve: 'Fanny PARENT', matiere: 'Français', evaluation: 'Dictée', note: '12/20' },
    { eleve: 'Fanny PARENT', matiere: 'Anglais', evaluation: 'Test oral', note: '14/20' },
  ];
  form = this.fb.group({
    eleve: ['', Validators.required],
    matiere: ['', Validators.required],
    evaluation: ['', Validators.required],
    note: ['', Validators.required],
  });

  get canManage() { return this.roleService.hasPermission(this.roleService.currentRole, 'grades:create'); }

  save() {
    this.message = ''; this.formError = '';
    if (this.form.invalid) { this.formError = 'Tous les champs sont obligatoires.'; return; }
    const v = this.form.getRawValue();
    const note = (v.note || '').trim();
    if (!/^(20|1?\d)([.,]\d{1,2})?\s*(\/\s*20)?$/.test(note)) {
      this.formError = 'Note invalide. Exemple : 15/20';
      return;
    }
    this.rows = [{ eleve: v.eleve!.trim(), matiere: v.matiere!.trim(), evaluation: v.evaluation!.trim(), note }, ...this.rows];
    this.message = 'Note enregistrée (démo).';
    this.form.reset();
  }
}
