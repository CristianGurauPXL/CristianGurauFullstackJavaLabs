# Maaltijdbox — frontend

Angular 21-frontend voor de case *Maaltijdboxen aan huis*. Gebruikt NgRx SignalStore voor de toestand en Vitest voor de unit tests.

## Opstarten

Twee terminals:

```bash
# 1. de mock-backend (poort 3000)
cd mock-backend
npm install
npm start

# 2. de frontend (poort 4200)
npm install
npm start
```

Surf naar http://localhost:4200, kies een gebruikersnaam en een rol, en klik op **Aanmelden**.

De mock-backend in `mock-backend/` vervangt de echte backend tot die bereikbaar is via de gateway. Hij is gebaseerd op `fake_backend/version1a` van de lector: gebruiker en rol komen uit de headers `X-USER` en `X-ROLE`.

## Configuratie

Alle configuratie staat in `src/environments/`:

| Bestand | Gebruikt door | `apiUrl` |
|---|---|---|
| `environment.development.ts` | `ng serve` | `http://localhost:3000` (mock-backend) |
| `environment.ts` | `ng build` | `http://localhost:8080` (API gateway) |

## Testen

```bash
npm test -- --watch=false --coverage
```

Het coveragerapport komt in `coverage/` (open `coverage/index.html`).

## Structuur

```
src/app/
├── core/
│   ├── guards/         authGuard: stuurt niet-aangemelde gebruikers naar /login
│   ├── interceptors/   authInterceptor: zet X-USER en X-ROLE op elke request
│   ├── models/         Recipe, User, Role
│   ├── services/       AuthService (wie is aangemeld), RecipeService (HTTP)
│   └── stores/         RecipeStore (NgRx SignalStore)
└── features/
    ├── login/          rol kiezen, zonder backend
    ├── welcome/        overzicht met de pagina's voor jouw rol
    └── weekmenu/       US1, met recipe-card
```

Een component praat nooit rechtstreeks met de backend: component → store → service → HttpClient.

## Status

| User story | Status |
|---|---|
| US1 — weekmenu bekijken | klaar |
| US2 — box samenstellen en bestellen | nog te doen |
| US3 — bestellingen opvolgen | nog te doen |
| US6 — bestelling annuleren | nog te doen |
