import { Component, OnInit, inject, signal } from '@angular/core';
import { AppShellComponent } from './layout/app-shell.component';
import { AuthService } from './core/auth.service';
import { LearnerContextService } from './core/learner-context.service';
import { CurrentUser } from './core/current-user.model';

@Component({
  selector: 'app-root',
  imports: [AppShellComponent],
  template: `
    <app-shell
      [user]="user()"
      [selectedLearnerId]="learnerContext.selectedLearnerId()"
      (selectedLearnerChange)="learnerContext.select($event)">
    </app-shell>
  `,
})
export class App {
  private readonly auth = inject(AuthService);
  readonly learnerContext = inject(LearnerContextService);
  readonly user = signal<CurrentUser | null>(null);

  ngOnInit(): void {
    this.auth.me().subscribe({ next: u => this.user.set(u), error: () => this.user.set(null) });
  }
}
