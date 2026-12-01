import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let root: HTMLElement;
  let auth: AuthService;
  let router: Router;

  function typeUsername(value: string) {
    const input = root.querySelector('#username') as HTMLInputElement;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function chooseRole(label: string) {
    const option = Array.from(root.querySelectorAll('label.role')).find((l) => l.textContent?.trim() === label);
    (option!.querySelector('input') as HTMLInputElement).click();
  }

  function submit() {
    (root.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    fixture.detectChanges();
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([])]
    });

    fixture = TestBed.createComponent(Login);
    root = fixture.nativeElement as HTMLElement;
    auth = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();
  });

  it('shows the three roles, with Klant selected by default', () => {
    const labels = Array.from(root.querySelectorAll('label.role')).map((l) => l.textContent?.trim());
    expect(labels).toEqual(['Klant', 'Medewerker', 'Chauffeur']);

    const checked = root.querySelector('input[type="radio"]:checked') as HTMLInputElement;
    expect(checked.closest('label')?.textContent?.trim()).toBe('Klant');
  });

  it('logs in as klant and goes to the welcome page', () => {
    typeUsername('an.peeters');
    submit();

    expect(auth.user()).toEqual({ username: 'an.peeters', role: 'KLANT' });
    expect(router.navigate).toHaveBeenCalledWith(['/welcome']);
  });

  it('logs in with the role that was chosen', () => {
    typeUsername('dirk.maes');
    chooseRole('Chauffeur');
    submit();

    expect(auth.user()).toEqual({ username: 'dirk.maes', role: 'CHAUFFEUR' });
  });

  it('does not log in and shows an error when the username is empty', () => {
    submit();

    expect(auth.isAuthenticated()).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
    expect(root.textContent).toContain('Vul een gebruikersnaam in.');
  });

  it('does not accept a username of only spaces', () => {
    typeUsername('   ');
    submit();

    expect(auth.isAuthenticated()).toBe(false);
    expect(root.textContent).toContain('Vul een gebruikersnaam in.');
  });
});
