import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../environments/environment';
import { Recipe } from '../models';
import { RecipeService } from './recipe.service';

describe('RecipeService', () => {
  let service: RecipeService;
  let httpTesting: HttpTestingController;

  const recipes: Recipe[] = [
    {
      id: 1,
      name: 'Romige paddenstoelenrisotto',
      description: 'Arborio met kastanjechampignons.',
      prepTimeMinutes: 35,
      servings: 2,
      allergens: ['melk']
    }
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });

    service = TestBed.inject(RecipeService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('findWeekMenu() does a GET on /api/recipes and returns the recipes', () => {
    let result: Recipe[] | undefined;

    service.findWeekMenu().subscribe((r) => (result = r));

    const req = httpTesting.expectOne(`${environment.apiUrl}/api/recipes`);
    expect(req.request.method).toBe('GET');
    req.flush(recipes);

    expect(result).toEqual(recipes);
  });

  it('findWeekMenu() passes an HTTP error on to the caller', () => {
    let status: number | undefined;

    service.findWeekMenu().subscribe({ error: (err) => (status = err.status) });

    httpTesting
      .expectOne(`${environment.apiUrl}/api/recipes`)
      .flush({ code: 'INTERNAL_ERROR', message: 'Something went wrong.' }, { status: 500, statusText: 'Server Error' });

    expect(status).toBe(500);
  });
});
