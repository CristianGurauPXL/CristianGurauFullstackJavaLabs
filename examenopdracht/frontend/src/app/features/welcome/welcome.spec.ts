import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { Welcome } from './welcome';

describe('Welcome', () => {
  function render() {
    const fixture = TestBed.createComponent(Welcome);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  function hrefs(root: HTMLElement) {
    return Array.from(root.querySelectorAll('a[href]')).map((a) => a.getAttribute('href'));
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Welcome],
      providers: [provideRouter([])]
    });
  });

  it('greets the logged-in user and shows the role', () => {
    TestBed.inject(AuthService).login('an.peeters', 'KLANT');
    const root = render();

    expect(root.querySelector('h1')?.textContent).toContain('Welkom, an.peeters');
    expect(root.textContent).toContain('aangemeld als klant');
  });

  it('links a klant to the weekmenu', () => {
    TestBed.inject(AuthService).login('an.peeters', 'KLANT');
    const root = render();

    expect(hrefs(root)).toContain('/weekmenu');
  });

  it('shows no klant pages to another role', () => {
    TestBed.inject(AuthService).login('dirk.maes', 'CHAUFFEUR');
    const root = render();

    expect(hrefs(root)).not.toContain('/weekmenu');
    expect(root.textContent).toContain("Voor deze rol zijn er nog geen pagina's beschikbaar.");
  });
});
