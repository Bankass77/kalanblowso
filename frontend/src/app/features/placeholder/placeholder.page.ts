import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-placeholder-page',
  standalone: true,
  template: `
    <div class="page">
      <h2>{{ title }}</h2>
      <p>Cette section sera disponible prochainement.</p>
    </div>
  `,
  styles: [`
    .page { background:#fff; border:1px solid #e5e7eb; border-radius:10px; padding:20px; }
    h2 { margin:0 0 8px; color:#1f5eff; }
    p { margin:0; color:#555; }
  `]
})
export class PlaceholderPage {
  private readonly route = inject(ActivatedRoute);
  title = this.route.snapshot.data['title'] ?? 'Section';
}
