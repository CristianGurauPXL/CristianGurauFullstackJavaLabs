import { TestBed } from '@angular/core/testing';

import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AuthService);
  });

  it('starts without a logged-in user', () => {
    expect(service.user()).toBeNull();
    expect(service.isAuthenticated()).toBe(false);
  });

  it('login() stores the trimmed username and the chosen role', () => {
    service.login('  an.peeters  ', 'KLANT');

    expect(service.user()).toEqual({ username: 'an.peeters', role: 'KLANT' });
    expect(service.isAuthenticated()).toBe(true);
  });

  it('login() again switches to the new role', () => {
    service.login('an.peeters', 'KLANT');
    service.login('an.peeters', 'CHAUFFEUR');

    expect(service.user()?.role).toBe('CHAUFFEUR');
  });

  it('logout() clears the user', () => {
    service.login('an.peeters', 'KLANT');
    service.logout();

    expect(service.user()).toBeNull();
    expect(service.isAuthenticated()).toBe(false);
  });
});
