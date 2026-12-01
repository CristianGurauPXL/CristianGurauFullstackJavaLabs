import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { ROLES, ROLE_LABELS, Role } from '../../core/models';
import { AuthService } from '../../core/services/auth.service';

/**
 * Login screen: pick a username and a role. There is no password and no backend call;
 * the case only asks to be able to switch roles.
 */
@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly roles = ROLES;
  protected readonly roleLabels = ROLE_LABELS;

  protected readonly form = new FormGroup({
    username: new FormControl('', {
      nonNullable: true,
      // pattern(/\S/): at least one non-space character, so "   " is not accepted.
      validators: [Validators.required, Validators.pattern(/\S/)]
    }),
    role: new FormControl<Role>('KLANT', { nonNullable: true, validators: [Validators.required] })
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { username, role } = this.form.getRawValue();
    this.auth.login(username, role);
    void this.router.navigate(['/welcome']);
  }
}
