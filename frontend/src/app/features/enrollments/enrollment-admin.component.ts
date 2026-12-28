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
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Gestion des inscriptions</h2>
        <p class="muted">Dossiers administratifs : création (PENDING), validation (ACTIVE), annulation, affectation. Données réelles.</p>
      </div>

      <div class="kpis">
        <div class="kpi"><span class="kpi__label">Validées</span><strong>{{ total(validated) }}</strong></div>
        <div class="kpi"><span class="kpi__label">En attente</span><strong>{{ total(pending) }}</strong></div>
        <div class="kpi"><span class="kpi__label">Taux validation</span><strong>{{ rate() }}%</strong></div>
      </div>

      <div class="card">
        <h3>Contexte</h3>
        <form class="row" (ngSubmit)="loadAll()">
          <label>Année scolaire
            <select [(ngModel)]="schoolYearId" name="schoolYearId" required>
              <option value="">Sélectionner une année</option>
              <option *ngFor="let y of schoolYears" [value]="y.id">{{ y.libelle }}{{ y.actif ? ' (active)' : '' }}</option>
            </select>
          </label>
          <label>Établissement (pour charger les classes)
            <select [(ngModel)]="establishmentId" name="establishmentId">
              <option value="">Sélectionner un établissement</option>
              <option *ngFor="let e of establishments" [value]="e.id">{{ e.nom }} ({{ e.code }})</option>
            </select>
          </label>
          <button type="submit" [disabled]="loadingStats || !schoolYearId">{{ loadingStats ? 'Chargement...' : 'Charger' }}</button>
        </form>
        <p class="error" *ngIf="statsError">{{ statsError }}</p>
      </div>

      <div class="cols">
        <div class="card">
          <h3>Validées (ACTIVE) par classe</h3>
          <table class="table"><thead><tr><th>Classe</th><th>Effectif</th></tr></thead>
            <tbody>
              <tr *ngFor="let r of validated"><td>{{className(r.classId)}}</td><td>{{r.total}}</td></tr>
              <tr *ngIf="!loadingStats && validated.length===0"><td colspan="2" class="empty">Aucune inscription validée pour ce contexte.</td></tr>
            </tbody>
          </table>
        </div>
        <div class="card">
          <h3>En attente (PENDING) par classe</h3>
          <table class="table"><thead><tr><th>Classe</th><th>Dossiers</th></tr></thead>
            <tbody>
              <tr *ngFor="let r of pending"><td>{{className(r.classId)}}</td><td>{{r.total}}</td></tr>
              <tr *ngIf="!loadingStats && pending.length===0"><td colspan="2" class="empty">Aucun dossier en attente.</td></tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3>Répartition filles / garçons (agrégat, inscriptions validées)</h3>
        <p class="muted">Donnée agrégée uniquement (aucune liste nominative). Catégories : F / M / Non renseigné.</p>
        <div class="kpis">
          <div class="kpi"><span class="kpi__label">Filles</span><strong>{{ sexTotal('F') }}</strong></div>
          <div class="kpi"><span class="kpi__label">Garçons</span><strong>{{ sexTotal('M') }}</strong></div>
          <div class="kpi"><span class="kpi__label">Non renseigné</span><strong>{{ sexTotal('NON_RENSEIGNE') }}</strong></div>
        </div>
        <table class="table" *ngIf="sexRows().length > 0">
          <thead><tr><th>Classe</th><th>Filles</th><th>Garçons</th><th>Non renseigné</th></tr></thead>
          <tbody>
            <tr *ngFor="let r of sexRows()">
              <td>{{className(r.classId)}}</td><td>{{r.f}}</td><td>{{r.m}}</td><td>{{r.nr}}</td>
            </tr>
          </tbody>
        </table>
        <p class="empty" *ngIf="sexRows().length===0">Aucune donnée de répartition pour ce contexte.</p>
      </div>

      <div class="card">
        <h3>Créer un dossier d'inscription</h3>
        <form class="grid" (ngSubmit)="confirmCreate()" #f="ngForm">
          <label>Élève
            <select [(ngModel)]="learnerId" name="learnerId" required>
              <option value="">Sélectionner un élève</option>
              <option *ngFor="let l of learners" [value]="l.id">{{ l.matricule }} - {{ l.nom }} {{ l.prenoms }}</option>
            </select>
          </label>
          <label>Année scolaire
            <select [(ngModel)]="schoolYearId" name="schoolYearId2" required>
              <option value="">Sélectionner une année</option>
              <option *ngFor="let y of schoolYears" [value]="y.id">{{ y.libelle }}</option>
            </select>
          </label>
          <div class="full recap" *ngIf="learnerId && schoolYearId">
            <strong>Récapitulatif :</strong> créer un dossier PENDING pour {{ learnerLabel(learnerId) }} sur {{ yearLabel(schoolYearId) }}.
          </div>
          <div class="actions full">
            <button type="submit" [disabled]="f.invalid || creating">{{ creating ? 'Création...' : 'Créer le dossier (PENDING)' }}</button>
            <span class="ok" *ngIf="message">{{ message }}</span>
            <span class="error" *ngIf="error">{{ error }}</span>
          </div>
        </form>
      </div>

      <div class="card">
        <h3>Dossiers d'inscription</h3>
        <p class="muted" *ngIf="!schoolYearId">Sélectionnez une année scolaire puis chargez.</p>
        <table class="table" *ngIf="schoolYearId">
          <thead><tr><th>Élève</th><th>Statut</th><th>Date</th><th>Actions</th></tr></thead>
          <tbody>
            <tr *ngFor="let e of enrollments">
              <td>{{ learnerLabel(e.learnerId) }}</td>
              <td>{{ e.status }}</td>
              <td>{{ e.dateInscription }}</td>
              <td class="actions">
                <button type="button" class="secondary" (click)="validate(e.id)" [disabled]="acting || e.status!=='PENDING'">Valider</button>
                <button type="button" class="secondary" (click)="cancel(e.id)" [disabled]="acting || (e.status!=='PENDING' && e.status!=='ACTIVE')">Annuler</button>
              </td>
            </tr>
            <tr *ngIf="enrollments.length===0"><td colspan="4" class="empty">Aucun dossier pour ce filtre.</td></tr>
          </tbody>
        </table>
        <p class="ok" *ngIf="actionMessage">{{ actionMessage }}</p>
        <p class="error" *ngIf="actionError">{{ actionError }}</p>
      </div>

      <div class="card">
        <h3>Affecter un élève à une classe</h3>
        <form class="grid" #g="ngForm">
          <label>Inscription (ACTIVE)
            <select [(ngModel)]="enrollmentId" name="enrollmentId">
              <option value="">Sélectionner une inscription</option>
              <option *ngFor="let e of activeEnrollments()" [value]="e.id">{{ learnerLabel(e.learnerId) }} - {{ e.dateInscription }}</option>
            </select>
          </label>
          <label>Classe
            <select [(ngModel)]="classId" name="classId">
              <option value="">Sélectionner une classe</option>
              <option *ngFor="let c of classes" [value]="c.id">{{ c.codeClasse }} (cap. {{ c.capacite }})</option>
            </select>
          </label>
          <div class="actions full">
            <button type="button" (click)="assign()" [disabled]="!enrollmentId || !classId || acting">Affecter à la classe</button>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3{margin:0;color:#1f5eff} .muted{margin:6px 0 0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:12px}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:12px}
    .row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input,select{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px;min-width:220px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    button.secondary{background:#eef2f7;color:#1a1a1a}
    button[disabled]{opacity:.6;cursor:not-allowed}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .cols{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:16px}
    .kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:12px}
    .kpi{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:6px}
    .kpi__label{color:#555;font-size:14px} .kpi strong{font-size:24px;color:#1f5eff}
    .empty{color:#666} .ok{color:#1e7a3a;font-size:14px} .error{color:#b42318;font-size:14px}
    .actions{display:flex;gap:8px;align-items:center;flex-wrap:wrap} .full{grid-column:1/-1}
    .recap{background:#f7f9fc;border:1px solid #e5e7eb;border-radius:8px;padding:10px;font-size:14px}
  `]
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
