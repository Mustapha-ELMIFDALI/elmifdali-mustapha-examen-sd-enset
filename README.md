# Examen SD - ENSET

POC d'une application bancaire pour gerer les beneficiaires et les virements (web ou mobile).

Architecture micro-services avec les patterns **CQRS** et **Event Sourcing** :
Spring Boot 3.5, Spring Cloud 2025, Axon Framework 4.10 + Axon Server, Spring AI (MCP), Angular 21 + Bootstrap.

## Architecture

![architecture](docs/screens/architecture.png)

| Module | Port | Role |
|---|---|---|
| core-api | - | commandes, evenements, requetes partages |
| discovery-service | 8761 | Eureka |
| config-service | 8888 | Spring Cloud Config (profil native) |
| gateway-service | 9999 | Spring Cloud Gateway (reactif) |
| beneficiary-service | 8081 | gestion des beneficiaires (CQRS / ES) + serveur MCP |
| transfer-service | 8082 | gestion des virements (CQRS / ES) + serveur MCP |
| chat-bot-service | 8083 | assistant (Spring AI + Gemini) client MCP |
| frontend | 4200 | Angular + Bootstrap |
| Axon Server | 8024 / 8124 | event store + bus de messages |

## Regles metier

- Beneficiaire : le RIB doit avoir 24 chiffres et une cle valide (modulo 97), validation simulee par une methode privee.
- Virement : montant > 100 DH et solde suffisant (methode privee qui simule le solde).
- Etats : `PENDING -> EXECUTED | REJECTED | CANCELED`, les autres etats sont finaux. Un virement instantane est execute directement.

## Lancer le projet

Avec Docker :

```
mvnw clean package
docker compose up -d --build
```

L'assistant a besoin de la variable `GEMINI_API_KEY`.

En local : lancer Axon Server, puis discovery, config, beneficiary, transfer, chat-bot, gateway, et `npm start` dans `frontend`.

## Quelques captures

![beneficiaires](docs/screens/beneficiaires.png)

![virements](docs/screens/virements.png)

![eureka](docs/screens/eureka.png)

![assistant](docs/screens/assistant.png)

## CI

Le workflow `.github/workflows/ci.yml` compile et teste le backend, build le frontend puis construit et pousse les images Docker.

## Tester l'API

Les fichiers `http/beneficiaries.http` et `http/transfers.http` contiennent des requetes pretes (IntelliJ / VS Code REST Client), toutes envoyees a la gateway.

RIB valides pour tester : `007780000123456789012396`, `230780000987654321098751`.
