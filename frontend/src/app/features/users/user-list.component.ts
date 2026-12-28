import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { UserService, UserView } from './user.service';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './user-list.component.html',
  styleUrl: './user-list.component.scss'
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
