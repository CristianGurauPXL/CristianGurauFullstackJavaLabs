# Beslissingen

## Week 8 - Analyse

- **Servicegrenzen:** recipe, order, inventory, delivery en notification, elk met een eigen MySQL-database. Zie het containerdiagram in `README.md`.
- **Synchroon vs. asynchroon:** order-service vraagt bij het bestellen synchroon (Feign) de ingrediënten aan recipe-service, de voorraad aan inventory-service en het leverslot aan delivery-service. Alles na de bevestiging gaat asynchroon via `order.confirmed` / `order.cancelled`.

## Week 9 - Frontend: opzet en US1

- **Gedaan:** Angular-project in `frontend/` met login, welkompagina en US1 (weekmenu). AuthService + authGuard + authInterceptor, RecipeStore (NgRx SignalStore), alle config via environments. Unit tests met Vitest.
- **Keuze:** zolang de backend er niet is, praat de frontend tegen een kleine Express-mock (`frontend/mock-backend`) met dezelfde paden en headers (`GET /api/recipes`, `X-USER` / `X-ROLE`). Zo hoeft er later alleen `apiUrl` te veranderen.
- **Keuze:** de login roept de backend niet aan; hij zet enkel gebruiker en rol in de AuthService. Bij herladen ben je afgemeld (niets in localStorage), zoals in het lesvoorbeeld.

## Week 10 - Backend: opzet en domeinmodel

- **Gedaan:** Maven multi-module project in `backend/` met de vijf services, elk een eigen MySQL-database via `docker-compose.yml`, en de Maven wrapper.
- **Keuze - ingrediënten:** recipe-service is eigenaar van `Ingredient`. inventory-service verwijst ernaar met het `ingredientId` en bewaart een kopie van naam en eenheid, zodat het voorraadscherm recipe-service niet hoeft aan te spreken. Bewuste *duplication of data*; een id verandert niet, een naam wel.
- **Keuze - hoeveelheden:** elk ingrediënt heeft een eenheid (gram, milliliter, stuk). Een recept bewaart de hoeveelheden voor zijn eigen aantal personen; order-service rekent om naar het gekozen aantal personen (`ceil(hoeveelheid × personen / servings)`).
- **Keuze - weekmenu:** geen apart weekmenu-object maar een vlag `onMenu` op een recept. Bewuste vereenvoudiging: er is geen user story die meerdere weken tegelijk nodig heeft.
- **Keuze - kopieën:** order-service bewaart de receptnaam per bestellijn, en `order.confirmed` bevat de nodige hoeveelheden per ingrediënt. Zo kan US3 de namen tonen zonder recipe-service, en hoeft inventory-service recipe-service nooit aan te spreken.
