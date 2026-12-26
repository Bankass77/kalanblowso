import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface CountRow { classId: string; total: number; }

@Component({
  selector: 'app-enrollment-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Inscriptions</h2>
        <p class="muted">Gestion administrative des dossiers (PENDING) et validation (ACTIVE).</p>
      </div>

      <div class="card">
        <h3>Compteurs par classe (année scolaire)</h3>
        <form class="row" (ngSubmit)="loadStats()">
          <label>ID année scolaire
            <input [(ngModel)]="schoolYearId" name="schoolYearId" placeholder="UUID année scolaire" required />
          </label>
          <button type="submit">Charger</button>
        </form>
        <p class="error" *ngIf="statsError">{{ statsError }}</p>
        <div class="cols">
          <div>
            <h4>Validées (ACTIVE)</h4>
            <table class="table"><thead><tr><th>Classe (ID)</th><th>Total</th></tr></thead>
              <tbody>
                <tr *ngFor="let r of validated"><td>{{r.classId}}</td><td>{{r.total}}</td></tr>
                <tr *ngIf="validated.length===0"><td colspan="2" class="empty">Aucune donnée.</td></tr>
              </tbody>
            </table>
          </div>
          <div>
            <h4>En attente (PENDING)</h4>
            <table class="table"><thead><tr><th>Classe (ID)</th><th>Total</th></tr></thead>
              <tbody>
                <tr *ngFor="let r of pending"><td>{{r.classId}}</td><td>{{r.total}}</td></tr>
                <tr *ngIf="pending.length===0"><td colspan="2" class="empty">Aucune donnée.</td></tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div class="card">
        <h3>Créer un dossier d'inscription (PENDING)</h3>
        <form class="grid" (ngSubmit)="create()" #f="ngForm">
          <label>ID apprenant <input [(ngModel)]="learnerId" name="learnerId" placeholder="UUID apprenant" required /></label>
          <label>ID année scolaire <input [(ngModel)]="schoolYearId" name="schoolYearId2" placeholder="UUID année scolaire" required /></label>
          <div class="actions full">
            <button type="submit" [disabled]="f.invalid">Créer le dossier</button>
            <span class="ok" *ngIf="message">{{ message }}</span>
            <span class="error" *ngIf="error">{{ error }}</span>
          </div>
        </form>
      </div>

      <div class="card">
        <h3>Valider une inscription</h3>
        <form class="row" (ngSubmit)="validate()">
          <label>ID inscription <input [(ngModel)]="enrollmentId" name="enrollmentId" placeholder="UUID inscription" required /></label>
          <button type="submit">Valider</button>
        </form>
        <p class="ok" *ngIf="validateMessage">{{ validateMessage }}</p>
        <p class="error" *ngIf="validateError">{{ validateError }}</p>
      </div>
    </div>
  `,
  styles: [`
    .page{display:grid;gap:16px} h2,h3,h4{margin:0;color:#1f5eff} .muted{margin:6px 0 0;color:#555}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:10px;padding:16px;display:grid;gap:12px}
    .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:12px}
    .row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}
    label{display:grid;gap:6px;font-size:14px;font-weight:600}
    input{padding:10px;border:1px solid #cfd7e3;border-radius:8px;min-height:40px;min-width:260px}
    button{min-height:40px;padding:8px 14px;border:none;border-radius:8px;background:#1f5eff;color:#fff;cursor:pointer;width:fit-content}
    .table{width:100%;border-collapse:collapse} th,td{padding:10px 8px;border-bottom:1px solid #eef0f3;text-align:left;font-size:14px}
    .cols{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:16px}
    .empty{color:#666} .ok{color:#1e7a3a;font-size:14px} .error{color:#b42318;font-size:14px}
    .actions{display:flex;gap:12px;align-items:center;flex-wrap:wrap} .full{grid-column:1/-1}
  `]
})
export class EnrollmentAdminComponent {
  private readonly http = inject(HttpClient);
  schoolYearId = '';
  learnerId = '';
  enrollmentId = '';
  validated: CountRow[] = [];
  pending: CountRow[] = [];
  message = ''; error = ''; statsError = ''; validateMessage = ''; validateError = '';

  loadStats() {
    this.statsError = '';
    if (!this.schoolYearId) return;
    this.http.get<CountRow[]>(`/api/enrollments/stats?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => this.validated = r, error: () => this.statsError = 'Impossible de charger les compteurs validés.' });
    this.http.get<CountRow[]>(`/api/enrollments/stats/pending?schoolYearId=${encodeURIComponent(this.schoolYearId)}`)
      .subscribe({ next: r => this.pending = r, error: () => this.statsError = 'Impossible de charger les compteurs en attente.' });
  }

  create() {
    this.message = ''; this.error = '';
    this.http.post<any>('/api/enrollments', { learnerId: this.learnerId, schoolYearId: this.schoolYearId }).subscribe({
      next: r => { this.message = `Dossier créé (${r.status || 'PENDING'}). ID: ${r.id}`; this.loadStats(); },
      error: (e) => this.error = e?.error?.detail || e?.error?.message || "Échec de création du dossier."
    });
  }

  validate() {
    this.validateMessage = ''; this.validateError = '';
    this.http.post(`/api/enrollments/${encodeURIComponent(this.enrollmentId)}/validate`, {}).subscribe({
      next: () => { this.validateMessage = 'Inscription validée.'; this.loadStats(); },
      error: (e) => this.validateError = e?.error?.detail || e?.error?.message || "Échec de validation."
    });
  }
}
