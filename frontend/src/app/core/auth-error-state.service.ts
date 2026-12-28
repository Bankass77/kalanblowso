import { Injectable, signal } from '@angular/core';

export interface SessionRefusedState {
  message: string;
  loginUrl: string;
}

@Injectable({ providedIn: 'root' })
export class AuthErrorStateService {
  readonly sessionRefused = signal<SessionRefusedState | null>(null);

  showSessionRefused(loginUrl: string): void {
    this.sessionRefused.set({
      message: 'Session refusée, reconnectez-vous',
      loginUrl,
    });
  }

  clear(): void {
    this.sessionRefused.set(null);
  }
}
