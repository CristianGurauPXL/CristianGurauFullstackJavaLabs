import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Recipe } from '../../../core/models';
import { RecipeCard } from './recipe-card';

describe('RecipeCard', () => {
  let fixture: ComponentFixture<RecipeCard>;

  const recipe: Recipe = {
    id: 1,
    name: 'Romige paddenstoelenrisotto',
    description: 'Arborio met kastanjechampignons.',
    prepTimeMinutes: 35,
    servings: 2,
    allergens: ['melk', 'selderij']
  };

  function render(r: Recipe) {
    fixture.componentRef.setInput('recipe', r);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [RecipeCard] });
    fixture = TestBed.createComponent(RecipeCard);
  });

  it('shows name, description, prep time and number of persons', () => {
    const root = render(recipe);

    expect(root.querySelector('h2')?.textContent).toBe('Romige paddenstoelenrisotto');
    expect(root.textContent).toContain('Arborio met kastanjechampignons.');
    expect(root.textContent).toContain('35 min');
    expect(root.textContent).toContain('2 personen');
  });

  it('shows one chip per allergen', () => {
    const root = render(recipe);

    const chips = Array.from(root.querySelectorAll('.chip')).map((c) => c.textContent?.trim());
    expect(chips).toEqual(['melk', 'selderij']);
  });

  it('says "Geen allergenen" when the recipe has none', () => {
    const root = render({ ...recipe, allergens: [] });

    expect(root.querySelectorAll('.chip').length).toBe(0);
    expect(root.textContent).toContain('Geen allergenen');
  });

  it('uses the singular "persoon" for one person', () => {
    const root = render({ ...recipe, servings: 1 });

    expect(root.textContent).toContain('1 persoon');
    expect(root.textContent).not.toContain('1 personen');
  });
});
