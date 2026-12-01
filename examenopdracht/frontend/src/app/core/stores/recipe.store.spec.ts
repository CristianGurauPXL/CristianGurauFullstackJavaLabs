import { TestBed } from '@angular/core/testing';
import { Subject, of, throwError } from 'rxjs';

import { Recipe } from '../models';
import { RecipeService } from '../services/recipe.service';
import { RecipeStore } from './recipe.store';

const seedRecipes: Recipe[] = [
  { id: 1, name: 'Risotto', description: 'Romig', prepTimeMinutes: 35, servings: 2, allergens: ['melk'] },
  { id: 2, name: 'Curry', description: 'Pittig', prepTimeMinutes: 30, servings: 4, allergens: [] }
];

function createRecipeServiceMock() {
  return {
    findWeekMenu: vi.fn(() => of(seedRecipes))
  };
}

describe('RecipeStore', () => {
  let store: InstanceType<typeof RecipeStore>;
  let recipeServiceMock: ReturnType<typeof createRecipeServiceMock>;

  beforeEach(() => {
    recipeServiceMock = createRecipeServiceMock();

    TestBed.configureTestingModule({
      providers: [RecipeStore, { provide: RecipeService, useValue: recipeServiceMock }]
    });

    store = TestBed.inject(RecipeStore);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('starts empty, not loading and without error', () => {
    expect(store.recipes()).toEqual([]);
    expect(store.count()).toBe(0);
    expect(store.loading()).toBe(false);
    expect(store.error()).toBeNull();
  });

  it('load() sets loading while the request runs, then stores the recipes', () => {
    const recipes$ = new Subject<Recipe[]>();
    recipeServiceMock.findWeekMenu.mockReturnValue(recipes$);

    store.load();
    expect(store.loading()).toBe(true);
    expect(store.error()).toBeNull();

    recipes$.next(seedRecipes);
    recipes$.complete();

    expect(store.loading()).toBe(false);
    expect(store.recipes()).toEqual(seedRecipes);
    expect(store.count()).toBe(2);
  });

  it('load() sets an error message and stops loading when the request fails', () => {
    recipeServiceMock.findWeekMenu.mockReturnValue(throwError(() => new Error('network')));

    store.load();

    expect(store.loading()).toBe(false);
    expect(store.recipes()).toEqual([]);
    expect(store.error()).toBe('Het weekmenu kon niet geladen worden.');
  });

  it('load() called again while a request runs cancels the first one and stays loading until the second answers', () => {
    const first$ = new Subject<Recipe[]>();
    const second$ = new Subject<Recipe[]>();
    recipeServiceMock.findWeekMenu.mockReturnValueOnce(first$).mockReturnValueOnce(second$);

    store.load();
    store.load();

    // switchMap unsubscribed from the first request ...
    expect(first$.observed).toBe(false);
    // ... but the second one is still running, so we are still loading.
    expect(store.loading()).toBe(true);

    second$.next(seedRecipes);
    second$.complete();

    expect(store.loading()).toBe(false);
    expect(store.recipes()).toEqual(seedRecipes);
  });

  it('load() clears a previous error when it is called again', () => {
    recipeServiceMock.findWeekMenu.mockReturnValueOnce(throwError(() => new Error('network')));
    store.load();
    expect(store.error()).not.toBeNull();

    store.load();

    expect(store.error()).toBeNull();
    expect(store.recipes()).toEqual(seedRecipes);
  });
});
