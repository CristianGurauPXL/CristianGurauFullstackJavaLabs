import { Component, input } from '@angular/core';

import { Recipe } from '../../../core/models';

/** Shows one recipe of the week menu. Presentational only: it gets its data through an input. */
@Component({
  selector: 'app-recipe-card',
  templateUrl: './recipe-card.html',
  styleUrl: './recipe-card.css'
})
export class RecipeCard {
  readonly recipe = input.required<Recipe>();
}
