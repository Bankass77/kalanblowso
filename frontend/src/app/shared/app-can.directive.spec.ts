import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Component } from '@angular/core';
import { AppCanDirective } from './app-can.directive';
import { RoleService } from '../core/role.service';

@Component({
  standalone: true,
  imports: [AppCanDirective],
  template: `<div *appCan="'users:create'">Content</div>`,
})
class TestComponent {}

describe('AppCanDirective', () => {
  let fixture: ComponentFixture<TestComponent>;
  let roleService: RoleService;

  beforeEach(() => {
    roleService = new RoleService();
    TestBed.configureTestingModule({
      imports: [TestComponent],
      providers: [{ provide: RoleService, useValue: roleService }],
    });
  });

  it('shows element when permission granted', () => {
    roleService.setRole('ADMIN');
    fixture = TestBed.createComponent(TestComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Content');
  });

  it('hides element when permission denied', () => {
    roleService.setRole('ELEVE');
    fixture = TestBed.createComponent(TestComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Content');
  });

  it('hides element when no role is set', () => {
    roleService.setRole(null);
    fixture = TestBed.createComponent(TestComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Content');
  });
});
