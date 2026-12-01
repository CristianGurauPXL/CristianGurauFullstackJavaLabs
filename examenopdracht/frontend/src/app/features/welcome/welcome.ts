import { LowerCasePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ROLE_LABELS, Role } from '../../core/models';
import { AuthService } from '../../core/services/auth.service';

/** A page the user can open from the welcome page. */
export interface NavItem {
  title: string;
  description: string;
  link: string;
  roles: Role[];
}

/** Every page of the app. The welcome page only shows the ones for the current role. */
export const NAV_ITEMS: NavItem[] = [
  {
    title: 'Weekmenu',
    description: 'Bekijk de recepten van deze week, met bereidingstijd, aantal personen en allergenen.',
    link: '/weekmenu',
    roles: ['KLANT']
  }
];

@Component({
  selector: 'app-welcome',
  imports: [RouterLink, LowerCasePipe],
  templateUrl: './welcome.html',
  styleUrl: './welcome.css'
})
export class Welcome {
  private readonly auth = inject(AuthService);

  protected readonly user = this.auth.user;
  protected readonly roleLabels = ROLE_LABELS;

  protected readonly items = computed(() => {
    const role = this.user()?.role;
    return NAV_ITEMS.filter((item) => role !== undefined && item.roles.includes(role));
  });
}
