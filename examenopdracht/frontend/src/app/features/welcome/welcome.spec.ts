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

  it('says there are no pages yet when the role has none', () => {
    TestBed.inject(AuthService).login('dirk.maes', 'CHAUFFEUR');
    const root = render();

    expect(root.querySelectorAll('a[href]').length).toBe(0);
    expect(root.textContent).toContain("Voor deze rol zijn er nog geen pagina's beschikbaar.");
  });
});
