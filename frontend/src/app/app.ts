import { Component, OnInit, inject, signal } from '@angular/core';
import { AppShellComponent } from './layout/app-shell.component';
import { AuthService } from './core/auth.service';
import { LearnerContextService } from './core/learner-context.service';
import { CurrentUser } from './core/current-user.model';
import { AuthErrorStateService } from './core/auth-error-state.service';

@Component({
  selector: 'app-root',
  imports: [AppShellComponent],
  template: `
    @if (authErrorState.sessionRefused(); as refused) {
      <div class="session-refused-banner" role="alert">
        <span>{{ refused.message }}</span>
        <a [href]="refused.loginUrl" (click)="clearSessionRefused()">Se reconnecter</a>
      </div>
    }
    <app-shell
      [user]="user()"
      [selectedLearnerId]="learnerContext.selectedLearnerId()"
      (selectedLearnerChange)="learnerContext.select($event)">
    </app-shell>
  `,
  styles: [`
    .session-refused-banner {
      background: #fff3cd;
      color: #664d03;
      border-bottom: 1px solid #ffecb5;
      padding: 0.75rem 1rem;
      display: flex;
      gap: 0.75rem;
      align-items: center;
      font-size: 0.95rem;
    }
    .session-refused-banner a { color: #664d03; font-weight: 600; }
  `],
})
export class App {
  private readonly auth = inject(AuthService);
  readonly learnerContext = inject(LearnerContextService);
  readonly authErrorState = inject(AuthErrorStateService);
  readonly user = signal<CurrentUser | null>(null);

  clearSessionRefused(): void {
    try { sessionStorage.removeItem('bff.auth.redirected'); } catch {}
    this.authErrorState.clear();
  }

  ngOnInit(): void {
    this.auth.me().subscribe({ next: u => this.user.set(u), error: () => this.user.set(null) });
  }
}
