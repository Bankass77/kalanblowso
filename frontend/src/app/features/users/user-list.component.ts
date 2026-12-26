import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserService, UserView } from './user.service';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="page">
      <div class="page__header">
        <h2>Utilisateurs et rôles</h2>
      </div>

      <p class="feedback feedback--success" *ngIf="successMessage">{{ successMessage }}</p>
      <p class="feedback feedback--error" *ngIf="errorMessage">{{ errorMessage }}</p>

      <form class="card form" [formGroup]="form" (ngSubmit)="save()">
        <h3>{{ editingId ? 'Modifier l’utilisateur' : 'Créer un utilisateur' }}</h3>
        <div class="grid">
          <label>Login
            <input formControlName="login" type="text" />
          </label>
          <label *ngIf="!editingId">Mot de passe
            <input formControlName="password" type="password" />
          </label>
          <label class="check" *ngIf="editingId">
            <input formControlName="actif" type="checkbox" /> Actif
          </label>
        </div>
        <div class="actions">
          <button type="submit" [disabled]="form.invalid && !editingId">{{ editingId ? 'Enregistrer' : 'Créer' }}</button>
          <button type="button" class="secondary" *ngIf="editingId" (click)="cancelEdit()">Annuler</button>
        </div>
      </form>

      <div class="card">
        <table class="table">
          <thead>
            <tr><th>Login</th><th>Statut</th><th>Actions</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let user of users">
              <td>{{ user.login }}</td>
              <td>{{ user.actif ? 'Actif' : 'Inactif' }}</td>
              <td class="row-actions">
                <button type="button" class="secondary" (click)="startEdit(user)">Modifier</button>
                <button type="button" class="danger" (click)="remove(user)">Supprimer</button>
              </td>
            </tr>
            <tr *ngIf="users.length === 0">
              <td colspan="3" class="empty">Aucun utilisateur.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .page { display: grid; gap: 16px; }
    .page__header h2 { margin: 0; color: #1f5eff; }
    .card { background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; padding: 16px; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 12px; }
    label { display: grid; gap: 6px; font-size: 14px; font-weight: 600; }
    input[type="text"], input[type="password"] { padding: 10px; border: 1px solid #cfd7e3; border-radius: 8px; font-size: 14px; }
    .check { align-items: center; grid-template-columns: auto 1fr; margin-top: 28px; }
    .actions, .row-actions { display: flex; gap: 8px; flex-wrap: wrap; }
    button { min-height: 40px; padding: 8px 14px; border: none; border-radius: 8px; background: #1f5eff; color: #fff; cursor: pointer; }
    button.secondary { background: #eef2f7; color: #1a1a1a; }
    button.danger { background: #d93025; }
    .table { width: 100%; border-collapse: collapse; }
    th, td { padding: 10px 8px; border-bottom: 1px solid #eef0f3; text-align: left; }
    .empty { color: #666; }
    .feedback { margin: 0; padding: 10px 12px; border-radius: 8px; }
    .feedback--success { background: #e8f5e9; color: #1e7a3a; }
    .feedback--error { background: #fdecea; color: #b42318; }
  `]
})
export class UserListComponent implements OnInit {
  private readonly userService = inject(UserService);
  private readonly fb = inject(FormBuilder);

  users: UserView[] = [];
  editingId: string | null = null;
  successMessage = '';
  errorMessage = '';

  form = this.fb.group({
    login: ['', Validators.required],
    password: [''],
    actif: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.userService.getUsers().subscribe({
      next: users => this.users = users,
      error: () => this.errorMessage = 'Impossible de charger les utilisateurs.'
    });
  }

  save(): void {
    this.successMessage = '';
    this.errorMessage = '';
    const value = this.form.getRawValue();

    if (this.editingId) {
      this.userService.updateUser(this.editingId, {
        login: value.login || undefined,
        actif: value.actif ?? undefined,
      }).subscribe({
        next: () => { this.successMessage = 'Utilisateur modifié.'; this.cancelEdit(); this.load(); },
        error: () => this.errorMessage = 'La modification a échoué.'
      });
      return;
    }

    if (!value.login || !value.password) {
      this.errorMessage = 'Le login et le mot de passe sont obligatoires.';
      return;
    }

    this.userService.createUser({
      login: value.login,
      passwordHash: value.password,
      actorId: '00000000-0000-0000-0000-000000000000',
      reason: 'Création par administrateur',
      operation: 'CREATE_USER'
    }).subscribe({
      next: () => {
        this.successMessage = 'Utilisateur créé.';
        this.form.reset({ login: '', password: '', actif: true });
        this.load();
      },
      error: () => this.errorMessage = 'La création a échoué.'
    });
  }

  startEdit(user: UserView): void {
    this.editingId = user.id;
    this.form.patchValue({ login: user.login, password: '', actif: user.actif });
    this.successMessage = '';
    this.errorMessage = '';
  }

  cancelEdit(): void {
    this.editingId = null;
    this.form.reset({ login: '', password: '', actif: true });
  }

  remove(user: UserView): void {
    this.successMessage = '';
    this.errorMessage = '';
    if (!confirm(`Supprimer l'utilisateur "${user.login}" ?`)) {
      return;
    }
    this.userService.deleteUser(user.id).subscribe({
      next: () => { this.successMessage = 'Utilisateur supprimé.'; this.load(); },
      error: () => this.errorMessage = 'La suppression a échoué.'
    });
  }
}
