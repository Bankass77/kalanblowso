import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { CurrentUser } from './current-user.model';
import { LearnerContextService } from './learner-context.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly learnerContext = inject(LearnerContextService);

  me(): Observable<CurrentUser> {
    return this.http.get<CurrentUser>('/bff/me').pipe(
      tap(user => this.learnerContext.resolveDefault(user.children ?? []))
    );
  }
}
