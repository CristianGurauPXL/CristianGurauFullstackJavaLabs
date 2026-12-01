# Beslissingen

## Week 8 - Analyse

- **Servicegrenzen:** recipe, order, inventory, delivery en notification, elk met een eigen MySQL-database. Zie het containerdiagram in `README.md`.
- **Synchroon vs. asynchroon:** order-service vraagt bij het bestellen synchroon (Feign) de ingrediënten aan recipe-service, de voorraad aan inventory-service en het leverslot aan delivery-service. Alles na de bevestiging gaat asynchroon via `order.confirmed` / `order.cancelled`.

## Week 9 - Frontend: opzet en US1

- **Gedaan:** Angular-project in `frontend/` met login, welkompagina en US1 (weekmenu). AuthService + authGuard + authInterceptor, RecipeStore (NgRx SignalStore), alle config via environments. Unit tests met Vitest.
- **Keuze:** zolang de backend er niet is, praat de frontend tegen een kleine Express-mock (`frontend/mock-backend`) met dezelfde paden en headers (`GET /api/recipes`, `X-USER` / `X-ROLE`). Zo hoeft er later alleen `apiUrl` te veranderen.
- **Keuze:** de login roept de backend niet aan; hij zet enkel gebruiker en rol in de AuthService. Bij herladen ben je afgemeld (niets in localStorage), zoals in het lesvoorbeeld.
