import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface CountRow { classId: string; total: number; }
interface SchoolYearOption { id: string; libelle: string; actif: boolean; }
interface LearnerOption { id: string; matricule: string; nom: string; prenoms: string; }
interface EnrollmentRow { id: string; learnerId: string; schoolYearId: string; status: string; dateInscription: string; }
interface ClassOption { id: string; codeClasse: string; niveauOrdre: number; capacite: number; }
interface EstablishmentOption { id: string; code: string; nom: string; }
interface SexRow { classId: string; sex: string; total: number; }

@Component({
  selector: 'app-enrollment-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './enrollment-admin.component.html',
  styleUrl: './enrollment-admin.component.scss'
})
export class EnrollmentAdminComponent implements OnInit {
  private readonly http = inject(HttpClient);
  schoolYearId = '';
  establishmentId = '';
  learnerId = '';
  enrollmentId = '';
  classId = '';
  schoolYears: SchoolYearOption[] = [];
  learners: LearnerOption[] = [];
  classes: ClassOption[] = [];
  establishments: EstablishmentOption[] = [];
  enrollments: EnrollmentRow[] = [];
  validated: CountRow[] = [];
  pending: CountRow[] = [];
  sexStats: SexRow[] = [];
  message = ''; error = ''; statsError = ''; actionMessage = ''; actionError = '';
  loadingStats = false; creating = false; acting = false;

  ngOnInit(): void {
    this.http.get<SchoolYearOption[]>('/bff/api/school-years').subscribe({ next: ys => this.schoolYears = ys, error: () => {} });
    this.http.get<LearnerOption[]>('/bff/api/learners').subscribe({ next: ls => this.learners = ls, error: () => {} });
    this.http.get<EstablishmentOption[]>('/bff/api/establishments').subscribe({ next: es => this.establishments = es, error: () => {} });
  }

  total(rows: CountRow[]) { return rows.reduce((s, r) => s + (Number(r.total) || 0), 0); }
  rate() { const v = this.total(this.validated); const p = this.total(this.pending); const d = v + p; return d ? Math.round((v / d) * 100) : 0; }
  learnerLabel(id: string) { const l = this.learners.find(x => x.id === id); return l ? `${l.matricule} - ${l.nom} ${l.prenoms}` : id; }
  yearLabel(id: string) { const y = this.schoolYears.find(x => x.id === id); return y ? y.libelle : id; }
  className(id: string) { const c = this.classes.find(x => x.id === id); return c ? `${c.codeClasse}` : id; }
  activeEnrollments() { return this.enrollments.filter(e => e.status === 'ACTIVE'); }
  sexTotal(sex: string) { return this.sexStats.filter(r => r.sex === sex).reduce((s,r) => s + (Number(r.total)||0), 0); }
  sexRows() {
    const map = new Map<string, {classId:string,f:number,m:number,nr:number}>();
    for (const r of this.sexStats) {
      const row = map.get(r.classId) || { classId: r.classId, f: 0, m: 0, nr: 0 };
      if (r.sex === 'F') row.f += Number(r.total)||0;
      else if (r.sex === 'M') row.m += Number(r.total)||0;
      else row.nr += Number(r.total)||0;
      map.set(r.classId, row);
    }
    return Array.from(map.values());
  }

  loadAll() {
    this.loadStats();
    this.loadEnrollments();
    this.loadClasses();
  }

  loadStats() {
    this.statsError = '';
    if (!this.schoolYearId) return;
    this.loadingStats = true;
    let done = 0;
    const finish = () => { done++; if (done >= 3) this.loadingStats = false; };
    this.http.get<CountRow[]>(`/bff/api/enrollments/stats?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => { this.validated = r; finish(); }, error: () => { this.statsError = 'Impossible de charger les compteurs validés.'; finish(); } });
    this.http.get<CountRow[]>(`/bff/api/enrollments/stats/pending?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => { this.pending = r; finish(); }, error: () => { this.statsError = 'Impossible de charger les compteurs en attente.'; finish(); } });
    this.http.get<SexRow[]>(`/bff/api/enrollments/stats/sex?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => { this.sexStats = r; finish(); }, error: () => { this.sexStats = []; finish(); } });
  }

  loadEnrollments() {
    if (!this.schoolYearId) return;
    this.http.get<EnrollmentRow[]>(`/bff/api/enrollments?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => this.enrollments = r, error: () => { this.enrollments = []; } });
  }

  loadClasses() {
    if (!this.schoolYearId || !this.establishmentId) { this.classes = []; return; }
    this.http.get<ClassOption[]>(`/bff/api/school-classes?establishmentId=${encodeURIComponent(this.establishmentId)}&schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => this.classes = r, error: () => { this.classes = []; } });
  }

  confirmCreate() {
    this.message = ''; this.error = '';
    if (!confirm('Confirmer la création du dossier PENDING ?')) return;
    this.creating = true;
    this.http.post<any>('/bff/api/enrollments', { learnerId: this.learnerId, schoolYearId: this.schoolYearId }).subscribe({
      next: r => { this.message = `Dossier créé (${r.status || 'PENDING'}).`; this.creating = false; this.loadAll(); },
      error: (e) => { this.error = e?.error?.detail || e?.error?.message || "Échec de création du dossier."; this.creating = false; }
    });
  }

  validate(id: string) {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/bff/api/enrollments/${encodeURIComponent(id)}/validate`, {}).subscribe({
      next: () => { this.actionMessage = 'Inscription validée (ACTIVE).'; this.acting = false; this.loadAll(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec de validation."; this.acting = false; }
    });
  }

  cancel(id: string) {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/bff/api/enrollments/${encodeURIComponent(id)}/cancel`, {}).subscribe({
      next: () => { this.actionMessage = 'Inscription annulée (CANCELLED).'; this.acting = false; this.loadAll(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec d'annulation."; this.acting = false; }
    });
  }

  assign() {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/bff/api/enrollments/${encodeURIComponent(this.enrollmentId)}/assign-class`, { schoolClassId: this.classId }).subscribe({
      next: () => { this.actionMessage = 'Élève affecté à la classe.'; this.acting = false; this.loadAll(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec d'affectation."; this.acting = false; }
    });
  }
}
