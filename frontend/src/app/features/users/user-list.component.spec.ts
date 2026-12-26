import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UserListComponent } from './user-list.component';
import { UserService } from './user.service';

describe('UserListComponent', () => {
  let fixture: ComponentFixture<UserListComponent>;
  let userService: jasmine.SpyObj<UserService>;

  beforeEach(() => {
    userService = jasmine.createSpyObj('UserService', ['getUsers']);
    userService.getUsers.and.returnValue(Promise.resolve([]));

    TestBed.configureTestingModule({
      imports: [UserListComponent],
      providers: [{ provide: UserService, useValue: userService }],
    });
  });

  it('creates successfully', () => {
    fixture = TestBed.createComponent(UserListComponent);
    expect(fixture).toBeDefined();
  });

  it('displays users from service', async () => {
    userService.getUsers.and.returnValue(
      Promise.resolve([{ id: '1', login: 'admin@test.ml', actif: true }])
    );
    fixture = TestBed.createComponent(UserListComponent);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('admin@test.ml');
  });
});
