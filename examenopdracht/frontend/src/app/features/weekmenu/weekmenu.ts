import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { RecipeStore } from '../../core/stores/recipe.store';
import { RecipeCard } from './recipe-card/recipe-card';

/** US1: the customer sees this week's menu with prep time, number of persons and allergens. */
@Component({
  selector: 'app-weekmenu',
  imports: [RouterLink, RecipeCard],
  templateUrl: './weekmenu.html',
  styleUrl: './weekmenu.css'
})
export class Weekmenu implements OnInit {
  private readonly store = inject(RecipeStore);

  protected readonly recipes = this.store.recipes;
  protected readonly count = this.store.count;
  protected readonly loading = this.store.loading;
  protected readonly error = this.store.error;

  ngOnInit(): void {
    this.store.load();
  }
}
