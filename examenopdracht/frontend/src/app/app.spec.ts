import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { App } from './app';
import { AuthService } from './core/services/auth.service';

describe('App', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])]
    });
  });

  function render() {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture;
  }

  it('shows the brand linking to the welcome page', () => {
    const root = render().nativeElement as HTMLElement;

    const brand = root.querySelector('a.brand');
    expect(brand?.textContent).toContain('Maaltijdbox');
    expect(brand?.getAttribute('href')).toBe('/welcome');
  });

  it('shows no user and no logout button when nobody is logged in', () => {
    const root = render().nativeElement as HTMLElement;

    expect(root.querySelector('.session')).toBeNull();
  });

  it('shows the logged-in user and role', () => {
    TestBed.inject(AuthService).login('an.peeters', 'KLANT');
    const root = render().nativeElement as HTMLElement;

    expect(root.querySelector('.session')?.textContent).toContain('an.peeters');
    expect(root.querySelector('.session')?.textContent).toContain('Klant');
  });

  it('logs out and goes to the login page', () => {
    const auth = TestBed.inject(AuthService);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    auth.login('an.peeters', 'KLANT');
    const fixture = render();

    (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('.session button')!.click();
    fixture.detectChanges();

    expect(auth.isAuthenticated()).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
    expect((fixture.nativeElement as HTMLElement).querySelector('.session')).toBeNull();
  });
});
