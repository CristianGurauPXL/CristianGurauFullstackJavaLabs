import { Injectable, computed, signal } from '@angular/core';

import { Role, User } from '../models';

/**
 * Keeps track of who is logged in and with which role.
 *
 * There is no real authentication in this case: the login screen only picks a username
 * and a role, without calling the backend. The authInterceptor sends both along as
 * X-USER / X-ROLE headers, and the backend uses them in its logic.
 *
 * Nothing is persisted: reloading the page logs the user out.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly _user = signal<User | null>(null);

  readonly user = this._user.asReadonly();
  readonly isAuthenticated = computed(() => this._user() !== null);

  login(username: string, role: Role): void {
    this._user.set({ username: username.trim(), role });
  }

  logout(): void {
    this._user.set(null);
  }
}
