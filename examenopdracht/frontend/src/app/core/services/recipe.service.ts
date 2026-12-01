import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Recipe } from '../models';

@Injectable({ providedIn: 'root' })
export class RecipeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/recipes`;

  /** US1: the recipes of this week's menu. */
  findWeekMenu(): Observable<Recipe[]> {
    return this.http.get<Recipe[]>(this.baseUrl);
  }
}
