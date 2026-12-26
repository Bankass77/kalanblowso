import { TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { AppShellComponent } from './app-shell.component';

describe('AppShellComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppShellComponent, RouterTestingModule],
    }).compileComponents();
  });

  it('shows child selector when more than one child', () => {
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.componentInstance.user = {
      accountId: 'a', login: 'parent', role: 'PARENT',
      children: [
        { learnerId: 'l1', matricule: 'M1', actif: true },
        { learnerId: 'l2', matricule: 'M2', actif: true },
      ]
    };
    fixture.componentInstance.selectedLearnerId = 'l1';
    fixture.detectChanges();
    const select = fixture.nativeElement.querySelector('select');
    expect(select).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('parent');
  });
});
