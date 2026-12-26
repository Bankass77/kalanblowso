import { Injectable, signal } from '@angular/core';

const KEY = 'kalanblowso.selectedLearnerId';

@Injectable({ providedIn: 'root' })
export class LearnerContextService {
  readonly selectedLearnerId = signal<string | null>(localStorage.getItem(KEY));

  select(learnerId: string | null): void {
    this.selectedLearnerId.set(learnerId);
    if (learnerId) {
      localStorage.setItem(KEY, learnerId);
    } else {
      localStorage.removeItem(KEY);
    }
  }

  resolveDefault(children: { learnerId: string }[]): string | null {
    const current = this.selectedLearnerId();
    if (current && children.some(c => c.learnerId === current)) {
      return current;
    }
    const first = children[0]?.learnerId ?? null;
    this.select(first);
    return first;
  }
}
