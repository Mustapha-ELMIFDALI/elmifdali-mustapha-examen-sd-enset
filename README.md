# Examen SD - ENSET

POC de gestion des beneficiaires et des virements bancaires.

Architecture micro-services avec CQRS et Event Sourcing (Spring Boot, Spring Cloud, Axon Framework).

## Modules

- core-api : commandes, evenements et requetes partages
- discovery-service : Eureka (port 8761)
- config-service : Spring Cloud Config (port 8888)

## Lancer

```
mvnw clean package
```
