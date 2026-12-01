import { computed, inject } from '@angular/core';
import { patchState, signalStore, withComputed, withMethods, withState } from '@ngrx/signals';
import { rxMethod } from '@ngrx/signals/rxjs-interop';
import { tapResponse } from '@ngrx/operators';
import { pipe, switchMap, tap } from 'rxjs';

import { Recipe } from '../models';
import { RecipeService } from '../services/recipe.service';

export type RecipeState = {
  recipes: Recipe[];
  loading: boolean;
  error: string | null;
};

const initialState: RecipeState = {
  recipes: [],
  loading: false,
  error: null
};

/** State of this week's menu (US1). Components read the signals; only the store changes them. */
export const RecipeStore = signalStore(
  { providedIn: 'root' },
  withState(initialState),
  withComputed(({ recipes }) => ({
    count: computed(() => recipes().length)
  })),
  withMethods((store, recipeService = inject(RecipeService)) => ({
    load: rxMethod<void>(
      pipe(
        tap(() => patchState(store, { loading: true, error: null })),
        // switchMap: if load() is called again while a request is running, the old one is cancelled.
        switchMap(() =>
          recipeService.findWeekMenu().pipe(
            // loading is set back to false in next/error, not in finalize: finalize also runs when
            // switchMap cancels an old request, and would then end the loading state of the new one.
            tapResponse({
              next: (recipes) => patchState(store, { recipes, loading: false }),
              error: () =>
                patchState(store, { error: 'Het weekmenu kon niet geladen worden.', loading: false })
            })
          )
        )
      )
    )
  }))
);
