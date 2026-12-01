# Maaltijdbox - backend

Spring Boot 4.0.8 · Spring Cloud 2025.1.3 · Java 21. Maven multi-module project: de root-`pom.xml` legt enkel versies vast, elke service declareert zelf zijn dependencies.

## Services

| Service              | Poort | Database (docker compose)       | Eigenaar van              |
|----------------------|-------|---------------------------------|---------------------------|
| recipe-service       | 8081  | `recipe-db` → localhost:3307    | Recipe, Ingredient        |
| order-service        | 8082  | `order-db` → localhost:3308     | Order, OrderLine          |
| inventory-service    | 8083  | `inventory-db` → localhost:3309 | StockItem                 |
| delivery-service     | 8084  | `delivery-db` → localhost:3310  | DeliverySlot, DeliveryRun |
| notification-service | 8085  | geen (logt enkel)               | —                         |

Discovery-service, config-service en gateway komen er in latere weken bij (week 11 en 12).

## Opstarten

```bash
# 1. de databases
docker compose up -d

# 2. alles bouwen en testen (Docker moet draaien: de tests starten een echte MySQL via Testcontainers)
./mvnw clean test          # Git Bash
mvnw.cmd clean test        # PowerShell / cmd

# 3. één service starten, bv. recipe-service
./mvnw -pl recipe-service spring-boot:run
```

Je hoeft Maven niet zelf te installeren: `mvnw` downloadt de juiste versie.

## API

Alle services volgen dezelfde afspraken: DTO's over de lijn (nooit entities), `201` bij aanmaken, `200` bij ophalen, `404` als iets niet bestaat, `400` bij een ongeldige body, `403` als je rol het niet mag, `409` bij een conflict. Fouten komen altijd terug als hetzelfde object:

```json
{ "code": "NOT_FOUND", "message": "Recipe 99 does not exist.", "status": 404, "path": "/api/recipes/99", "timestamp": "…" }
```

Bij een validatiefout staat er per veld wat er mis is in `details`. De rol komt uit de header `X-ROLE` (`KLANT`, `MEDEWERKER`, `CHAUFFEUR`).

### recipe-service

| Methode | Pad | Wie | Wat |
|---|---|---|---|
| GET | `/api/recipes` | iedereen | US1: het weekmenu (recepten met `onMenu = true`) |
| GET | `/api/recipes?all=true` | iedereen | alle recepten, ook die niet op het menu staan |
| GET | `/api/recipes/{id}` | iedereen | één recept met ingrediënten en hoeveelheden (ook voor order-service via Feign) |
| POST | `/api/recipes` | MEDEWERKER | recept toevoegen |
| PUT | `/api/recipes/{id}` | MEDEWERKER | recept aanpassen |
| GET | `/api/ingredients` | iedereen | alle ingrediënten |
| POST | `/api/ingredients` | MEDEWERKER | ingrediënt toevoegen (`409` als de naam al bestaat) |

Bij de eerste start vult recipe-service een lege database met 30 ingrediënten en 8 recepten (`DataSeeder`).
