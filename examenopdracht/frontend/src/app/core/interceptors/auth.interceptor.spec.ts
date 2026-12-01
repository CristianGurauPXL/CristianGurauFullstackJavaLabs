import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuthService } from '../services/auth.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpTesting: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()]
    });

    http = TestBed.inject(HttpClient);
    httpTesting = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('sends the request unchanged when nobody is logged in', () => {
    http.get('/api/recipes').subscribe();

    const req = httpTesting.expectOne('/api/recipes');
    expect(req.request.headers.has('X-USER')).toBe(false);
    expect(req.request.headers.has('X-ROLE')).toBe(false);
    req.flush([]);
  });

  it('adds X-USER and X-ROLE of the logged-in user', () => {
    auth.login('an.peeters', 'KLANT');

    http.get('/api/recipes').subscribe();

    const req = httpTesting.expectOne('/api/recipes');
    expect(req.request.headers.get('X-USER')).toBe('an.peeters');
    expect(req.request.headers.get('X-ROLE')).toBe('KLANT');
    req.flush([]);
  });

  it('uses the new role after switching roles', () => {
    auth.login('an.peeters', 'KLANT');
    auth.login('an.peeters', 'MEDEWERKER');

    http.get('/api/recipes').subscribe();

    const req = httpTesting.expectOne('/api/recipes');
    expect(req.request.headers.get('X-ROLE')).toBe('MEDEWERKER');
    req.flush([]);
  });
});
