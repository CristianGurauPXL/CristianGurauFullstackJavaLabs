import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';

import { Recipe } from '../../core/models';
import { RecipeService } from '../../core/services/recipe.service';
import { RecipeStore } from '../../core/stores/recipe.store';
import { RecipeCard } from './recipe-card/recipe-card';
import { Weekmenu } from './weekmenu';

const seedRecipes: Recipe[] = [
  { id: 1, name: 'Risotto', description: 'Romig', prepTimeMinutes: 35, servings: 2, allergens: ['melk'] },
  { id: 2, name: 'Curry', description: 'Pittig', prepTimeMinutes: 30, servings: 4, allergens: [] },
  { id: 3, name: 'Shakshuka', description: 'Met feta', prepTimeMinutes: 20, servings: 2, allergens: ['eieren'] }
];

function createRecipeServiceStub() {
  return {
    findWeekMenu: vi.fn(() => of(seedRecipes))
  };
}

describe('Weekmenu', () => {
  let recipeServiceStub: ReturnType<typeof createRecipeServiceStub>;

  function render() {
    const fixture = TestBed.createComponent(Weekmenu);
    fixture.detectChanges();
    return fixture;
  }

  beforeEach(() => {
    recipeServiceStub = createRecipeServiceStub();

    TestBed.configureTestingModule({
      imports: [Weekmenu],
      providers: [provideRouter([]), RecipeStore, { provide: RecipeService, useValue: recipeServiceStub }]
    });
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('loads the week menu and renders one card per recipe', () => {
    const fixture = render();

    expect(recipeServiceStub.findWeekMenu).toHaveBeenCalledTimes(1);
    expect(fixture.debugElement.queryAll(By.directive(RecipeCard)).length).toBe(3);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Shakshuka');
  });

  it('shows how many recipes there are this week', () => {
    const root = render().nativeElement as HTMLElement;

    expect(root.textContent).toContain('3 recepten deze week');
  });

  it('uses the singular when there is one recipe', () => {
    recipeServiceStub.findWeekMenu.mockReturnValue(of([seedRecipes[0]]));
    const root = render().nativeElement as HTMLElement;

    expect(root.textContent).toContain('1 recept deze week');
  });

  it('links back to the welcome page', () => {
    const root = render().nativeElement as HTMLElement;

    const back = root.querySelector('a.back-link');
    expect(back?.getAttribute('href')).toBe('/welcome');
  });

  it('shows a loading message until the recipes arrive', () => {
    const recipes$ = new Subject<Recipe[]>();
    recipeServiceStub.findWeekMenu.mockReturnValue(recipes$);

    const fixture = render();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Weekmenu laden…');

    recipes$.next(seedRecipes);
    recipes$.complete();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Weekmenu laden…');
  });

  it('shows an error when loading fails, and no empty-menu message', () => {
    recipeServiceStub.findWeekMenu.mockReturnValue(throwError(() => new Error('network')));
    const root = render().nativeElement as HTMLElement;

    expect(root.querySelector('[role="alert"]')?.textContent).toContain('Het weekmenu kon niet geladen worden.');
    expect(root.textContent).not.toContain('nog geen recepten');
  });

  it('shows a message when there are no recipes this week', () => {
    recipeServiceStub.findWeekMenu.mockReturnValue(of([]));
    const root = render().nativeElement as HTMLElement;

    expect(root.textContent).toContain('Er staan deze week nog geen recepten op het menu.');
  });
});
