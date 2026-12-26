import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService, UserView } from './user.service';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h2>Utilisateurs</h2>
    <table>
      <thead>
        <tr><th>Login</th><th>Actif</th></tr>
      </thead>
      <tbody>
        <tr *ngFor="let u of users">
          <td>{{ u.login }}</td>
          <td>{{ u.actif ? 'Oui' : 'Non' }}</td>
        </tr>
      </tbody>
    </table>
  `,
})
export class UserListComponent implements OnInit {
  private readonly userService = inject(UserService);
  users: UserView[] = [];

  async ngOnInit(): Promise<void> {
    this.users = await this.userService.getUsers();
  }
}
