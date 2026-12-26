import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { CurrentUser } from './current-user.model';
import { LearnerContextService } from './learner-context.service';
import { RoleService } from './role.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly learnerContext = inject(LearnerContextService);
  private readonly roleService = inject(RoleService);

  me(): Observable<CurrentUser> {
    return this.http.get<CurrentUser>('/bff/me').pipe(
      tap(user => {
        this.roleService.setRole(user.role ?? null);
        this.learnerContext.resolveDefault(user.children ?? []);
      })
    );
  }
}
