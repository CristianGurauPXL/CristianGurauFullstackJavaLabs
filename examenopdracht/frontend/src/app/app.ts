import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';

import { ROLE_LABELS } from './core/models';
import { AuthService } from './core/services/auth.service';

/** The shell: a top bar with the logged-in user, and the routed page below it. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly user = this.auth.user;
  protected readonly roleLabels = ROLE_LABELS;

  protected logout(): void {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
