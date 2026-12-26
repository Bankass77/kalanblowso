import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface CountRow { classId: string; total: number; }
interface SchoolYearOption { id: string; libelle: string; actif: boolean; }

@Component({
  selector: 'app-enrollment-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Gestion des inscriptions</h2>
        <p class="muted">Dossiers administratifs : création (PENDING), validation (ACTIVE), annulation, affectation.</p>
      </div>

      <div class="kpis">
        <div class="kpi"><span class="kpi__label">Validées</span><strong>{{ total(validated) }}</strong></div>
        <div class="kpi"><span class="kpi__label">En attente</span><strong>{{ total(pending) }}</strong></div>
        <div class="kpi"><span class="kpi__label">Taux validation</span><strong>{{ rate() }}%</strong></div>
      </div>

      <div class="card">
        <h3>Contexte</h3>
        <form class="row" (ngSubmit)="loadStats()">
          <label>Année scolaire
            <select [(ngModel)]="schoolYearId" name="schoolYearId" required>
              <option value="">Sélectionner une année</option>
              <option *ngFor="let y of schoolYears" [value]="y.id">{{ y.libelle }}{{ y.actif ? ' (active)' : '' }}</option>
            </select>
          </label>
          <button type="submit" [disabled]="loadingStats || !schoolYearId">{{ loadingStats ? 'Chargement...' : 'Charger les indicateurs' }}</button>
        </form>
        <p class="muted" *ngIf="schoolYears.length===0">Aucune année scolaire trouvée (vérifier la connexion/API).</p>
        <p class="error" *ngIf="statsError">{{ statsError }}</p>
      </div>

      <div class="cols">
        <div class="card">
          <h3>Validées (ACTIVE)</h3>
          <table class="table"><thead><tr><th>Classe</th><th>Effectif</th></tr></thead>
            <tbody>
              <tr *ngFor="let r of validated"><td>{{r.classId}}</td><td>{{r.total}}</td></tr>
              <tr *ngIf="!loadingStats && validated.length===0"><td colspan="2" class="empty">Aucune inscription validée pour ce contexte.</td></tr>
            </tbody>
          </table>
        </div>
        <div class="card">
          <h3>En attente (PENDING)</h3>
          <table class="table"><thead><tr><th>Classe</th><th>Dossiers</th></tr></thead>
            <tbody>
              <tr *ngFor="let r of pending"><td>{{r.classId}}</td><td>{{r.total}}</td></tr>
              <tr *ngIf="!loadingStats && pending.length===0"><td colspan="2" class="empty">Aucun dossier en attente.</td></tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3>Créer un dossier d'inscription</h3>
        <form class="grid" (ngSubmit)="confirmCreate()" #f="ngForm">
          <label>Référence élève <input [(ngModel)]="learnerId" name="learnerId" placeholder="Référence élève" required /></label>
          <label>Année scolaire
            <select [(ngModel)]="schoolYearId" name="schoolYearId2" required>
              <option value="">Sélectionner une année</option>
              <option *ngFor="let y of schoolYears" [value]="y.id">{{ y.libelle }}</option>
            </select>
          </label>
          <div class="full recap" *ngIf="learnerId && schoolYearId">
            <strong>Récapitulatif :</strong> créer un dossier PENDING pour l'élève <code>{{learnerId}}</code> sur l'année <code>{{schoolYearId}}</code>.
          </div>
          <div class="actions full">
            <button type="submit" [disabled]="f.invalid || creating">{{ creating ? 'Création...' : 'Créer le dossier (PENDING)' }}</button>
            <span class="ok" *ngIf="message">{{ message }}</span>
            <span class="error" *ngIf="error">{{ error }}</span>
          </div>
        </form>
      </div>

      <div class="card">
        <h3>Gérer un dossier</h3>
        <form class="grid" #g="ngForm">
          <label>Référence inscription <input [(ngModel)]="enrollmentId" name="enrollmentId" placeholder="Référence inscription" required /></label>
          <label>Référence classe (pour affectation) <input [(ngModel)]="classId" name="classId" placeholder="Référence classe" /></label>
          <div class="actions full">
            <button type="button" (click)="validate()" [disabled]="!enrollmentId || acting">Valider (ACTIVE)</button>
            <button type="button" class="secondary" (click)="cancel()" [disabled]="!enrollmentId || acting">Annuler</button>
            <button type="button" class="secondary" (click)="assign()" [disabled]="!enrollmentId || !classId || acting">Affecter à la classe</button>
          </div>
          <p class="ok full" *ngIf="actionMessage">{{ actionMessage }}</p>
          <p class="error full" *ngIf="actionError">{{ actionError }}</p>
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
    input{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px;min-width:240px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    button.secondary{background:#eef2f7;color:#1a1a1a}
    button[disabled]{opacity:.6;cursor:not-allowed}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .cols{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:16px}
    .kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:12px}
    .kpi{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:6px}
    .kpi__label{color:#555;font-size:14px} .kpi strong{font-size:24px;color:#1f5eff}
    .empty{color:#666} .ok{color:#1e7a3a;font-size:14px} .error{color:#b42318;font-size:14px}
    .actions{display:flex;gap:12px;align-items:center;flex-wrap:wrap} .full{grid-column:1/-1}
    .recap{background:#f7f9fc;border:1px solid #e5e7eb;border-radius:8px;padding:10px;font-size:14px}
    code{background:#eef2f7;padding:2px 4px;border-radius:4px}
  `]
})
export class EnrollmentAdminComponent implements OnInit {
  private readonly http = inject(HttpClient);
  schoolYearId = '';
  learnerId = '';
  enrollmentId = '';
  classId = '';
  schoolYears: SchoolYearOption[] = [];
  validated: CountRow[] = [];
  pending: CountRow[] = [];
  message = ''; error = ''; statsError = ''; actionMessage = ''; actionError = '';
  loadingStats = false; creating = false; acting = false;

  ngOnInit(): void {
    this.http.get<SchoolYearOption[]>('/api/school-years').subscribe({ next: ys => this.schoolYears = ys, error: () => {} });
  }

  total(rows: CountRow[]) { return rows.reduce((s, r) => s + (Number(r.total) || 0), 0); }
  rate() { const v = this.total(this.validated); const p = this.total(this.pending); const d = v + p; return d ? Math.round((v / d) * 100) : 0; }

  loadStats() {
    this.statsError = '';
    if (!this.schoolYearId) return;
    this.loadingStats = true;
    let done = 0;
    const finish = () => { done++; if (done >= 2) this.loadingStats = false; };
    this.http.get<CountRow[]>(`/api/enrollments/stats?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => { this.validated = r; finish(); }, error: () => { this.statsError = 'Impossible de charger les compteurs validés.'; finish(); } });
    this.http.get<CountRow[]>(`/api/enrollments/stats/pending?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => { this.pending = r; finish(); }, error: () => { this.statsError = 'Impossible de charger les compteurs en attente.'; finish(); } });
  }

  confirmCreate() {
    this.message = ''; this.error = '';
    if (!confirm('Confirmer la création du dossier PENDING ?')) return;
    this.creating = true;
    this.http.post<any>('/api/enrollments', { learnerId: this.learnerId, schoolYearId: this.schoolYearId }).subscribe({
      next: r => { this.message = `Dossier créé (${r.status || 'PENDING'}). Référence : ${r.id}`; this.creating = false; this.loadStats(); },
      error: (e) => { this.error = e?.error?.detail || e?.error?.message || "Échec de création du dossier."; this.creating = false; }
    });
  }

  validate() {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/api/enrollments/${encodeURIComponent(this.enrollmentId)}/validate`, {}).subscribe({
      next: () => { this.actionMessage = 'Inscription validée (ACTIVE).'; this.acting = false; this.loadStats(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec de validation."; this.acting = false; }
    });
  }

  cancel() {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/api/enrollments/${encodeURIComponent(this.enrollmentId)}/cancel`, {}).subscribe({
      next: () => { this.actionMessage = 'Inscription annulée (CANCELLED).'; this.acting = false; this.loadStats(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec d'annulation."; this.acting = false; }
    });
  }

  assign() {
    this.actionMessage = ''; this.actionError = ''; this.acting = true;
    this.http.post(`/api/enrollments/${encodeURIComponent(this.enrollmentId)}/assign-class`, { schoolClassId: this.classId }).subscribe({
      next: () => { this.actionMessage = 'Élève affecté à la classe.'; this.acting = false; this.loadStats(); },
      error: (e) => { this.actionError = e?.error?.detail || e?.error?.message || "Échec d'affectation."; this.acting = false; }
    });
  }
}
