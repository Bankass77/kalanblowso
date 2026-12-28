import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { SelectModule } from 'primeng/select';
import { AbsenceService, AbsenceView } from './absence.service';
import { RoleService } from '../../core/role.service';
import { LearnerContextService } from '../../core/learner-context.service';
import { AuthService } from '../../core/auth.service';
import { EstablishmentService, EstablishmentView } from '../../core/establishment.service';

interface EnrollmentOptionRow { id: string; learnerId: string; status: string; dateInscription: string; }

@Component({
  selector: 'app-absence-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, SelectModule],
  templateUrl: './absence-list.component.html',
  styleUrl: './absence-list.component.scss'
})
export class AbsenceListComponent implements OnInit {
  private readonly absenceService = inject(AbsenceService);
  private readonly roleService = inject(RoleService);
  private readonly learnerContext = inject(LearnerContextService);
  private readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  private readonly establishmentService = inject(EstablishmentService);

  absences: AbsenceView[] = [];
  establishments: EstablishmentView[] = [];
  schoolYears: Array<{ id: string; libelle: string; actif: boolean }> = [];
  enrollments: EnrollmentOptionRow[] = [];
  selectedEstablishmentId = '';
  selectedSchoolYearId = '';
  enrollmentsLoaded = false;
  successMessage = '';
  errorMessage = '';

  form = this.fb.group({
    learnerId: ['', Validators.required],
    enrollmentId: ['', Validators.required],
    status: ['ABSENT', Validators.required],
    date: ['', Validators.required],
  });

  get canCreate(): boolean {
    return this.roleService.hasPermission(this.roleService.currentRole, 'absences:create');
  }
  get establishmentOptions() { return this.establishments.map(e => ({ id: e.id, label: e.code ? `${e.nom} (${e.code})` : e.nom })); }
  get schoolYearOptions() { return this.schoolYears.map(y => ({ id: y.id, label: y.actif ? `${y.libelle} (active)` : y.libelle })); }
  get enrollmentOptions() {
    return this.enrollments.map(e => ({ id: e.id, label: `Inscription ${this.shortId(e.id)} — élève ${this.shortId(e.learnerId)} (${e.status})` }));
  }

  ngOnInit(): void {
    this.load();
    if (this.canCreate) {
      this.establishmentService.list().subscribe({
        next: list => {
          this.establishments = list;
          if (list.length === 1) { this.selectedEstablishmentId = list[0].id; this.onEstablishmentChange(); }
        }
      });
    }
  }

  onEstablishmentChange(): void {
    this.selectedSchoolYearId = '';
    this.schoolYears = [];
    this.enrollments = [];
    this.enrollmentsLoaded = false;
    this.form.patchValue({ enrollmentId: '', learnerId: '' });
    if (!this.selectedEstablishmentId) return;
    this.http.get<Array<{id: string; libelle: string; actif: boolean}>>(`/bff/api/school-years?etablissementId=${encodeURIComponent(this.selectedEstablishmentId)}`)
      .subscribe({
        next: ys => {
          this.schoolYears = ys;
          const active = ys.find(y => y.actif);
          if (active) { this.selectedSchoolYearId = active.id; this.loadEnrollments(); }
          else if (ys.length === 1) { this.selectedSchoolYearId = ys[0].id; this.loadEnrollments(); }
        }
      });
  }

  loadEnrollments(): void {
    this.enrollments = [];
    this.enrollmentsLoaded = false;
    this.form.patchValue({ enrollmentId: '', learnerId: '' });
    if (!this.selectedSchoolYearId) return;
    this.http.get<EnrollmentOptionRow[]>(`/bff/api/enrollments?schoolYearId=${encodeURIComponent(this.selectedSchoolYearId)}`)
      .subscribe({
        next: rows => { this.enrollments = rows; this.enrollmentsLoaded = true; },
        error: () => { this.enrollmentsLoaded = true; }
      });
  }

  onEnrollmentChange(): void {
    const enrollmentId = this.form.value.enrollmentId;
    const found = this.enrollments.find(e => e.id === enrollmentId);
    this.form.patchValue({ learnerId: found?.learnerId ?? '' });
  }

  shortId(value: string | null | undefined): string {
    if (!value) return '';
    return value.length > 8 ? `${value.slice(0, 8)}…` : value;
  }

  load(): void {
    const role = this.roleService.currentRole;
    if (role === 'ELEVE' || role === 'PARENT') {
      const learnerId = this.learnerContext.selectedLearnerId();
      if (learnerId) {
        this.loadForLearner(learnerId);
        return;
      }
      this.auth.me().subscribe({
        next: user => {
          const id = this.learnerContext.selectedLearnerId() ?? user.children?.[0]?.learnerId ?? null;
          if (!id) { this.errorMessage = "Aucun élève sélectionné."; return; }
          this.learnerContext.select(id);
          this.loadForLearner(id);
        },
        error: () => this.errorMessage = "Aucun élève sélectionné."
      });
      return;
    }

    this.absenceService.getAbsences().subscribe({
      next: absences => this.absences = absences,
      error: () => this.errorMessage = 'Impossible de charger les absences.'
    });
  }

  private loadForLearner(learnerId: string): void {
    this.errorMessage = '';
    this.absenceService.getAbsencesForLearner(learnerId).subscribe({
      next: absences => this.absences = absences,
      error: () => this.errorMessage = 'Impossible de charger les absences.'
    });
  }

  create(): void {
    this.successMessage = '';
    this.errorMessage = '';
    if (this.form.invalid) return;
    const value = this.form.getRawValue();
    this.absenceService.createAbsence({
      enrollmentId: value.enrollmentId!,
      learnerId: value.learnerId!,
      status: value.status!,
      date: value.date!,
    }).subscribe({
      next: () => {
        this.successMessage = 'Absence enregistrée.';
        this.form.reset({ learnerId: '', enrollmentId: '', status: 'ABSENT', date: '' });
        this.load();
      },
      error: () => this.errorMessage = "L'enregistrement a échoué."
    });
  }
}
