# Maaltijdbox — backend

Spring Boot 4.0.8 · Spring Cloud 2025.1.3 · Java 21. Maven multi-module project: de root-`pom.xml` legt enkel versies vast, elke service declareert zelf zijn dependencies.

## Services

| Service | Poort | Database (docker compose) | Eigenaar van |
|---|---|---|---|
| recipe-service | 8081 | `recipe-db` → localhost:3307 | Recipe, Ingredient |
| order-service | 8082 | `order-db` → localhost:3308 | Order, OrderLine |
| inventory-service | 8083 | `inventory-db` → localhost:3309 | StockItem |
| delivery-service | 8084 | `delivery-db` → localhost:3310 | DeliverySlot, DeliveryRun |
| notification-service | 8085 | geen (logt enkel) | — |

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
