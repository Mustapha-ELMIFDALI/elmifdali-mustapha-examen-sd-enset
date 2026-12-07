<p align="center">
  <img src="docs/enset_logo.png" alt="ENSET Mohammedia" width="420">
</p>

<h1 align="center">Gestion des bénéficiaires et des virements bancaires</h1>

<p align="center">
  <b>Examen Systèmes Distribués</b> · Master SDIA · ENSET Mohammedia 2026-2027<br>
  Architecture micro-services · CQRS · Event Sourcing · Axon · Spring Cloud · MCP · Angular
</p>

<p align="center">
  Réalisé par <b>Mustapha EL MIFDALI</b>
</p>

---

## Sommaire

1. [Objectif](#1-objectif)
2. [Architecture technique](#2-architecture-technique)
3. [Service des bénéficiaires](#3-service-des-bénéficiaires)
4. [Service des virements](#4-service-des-virements)
5. [Assistant conversationnel (MCP)](#5-assistant-conversationnel-mcp)
6. [Services techniques](#6-services-techniques)
7. [Interface web](#7-interface-web)
8. [DevOps](#8-devops)
9. [Sécurité](#9-sécurité)
10. [Lancer le projet](#10-lancer-le-projet)

---

## 1. Objectif

POC d'une application web qui permet aux clients d'une banque de gérer leurs **bénéficiaires** et leurs **virements** depuis le web ou un mobile.
Les micro-services communiquent de façon asynchrone via **Axon Server**, qui joue à la fois le rôle de bus de messages et d'**Event Store**.

| Technologie | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.6 |
| Spring Cloud | 2025.0.0 |
| Axon Framework / Axon Server | 4.10.3 |
| Spring AI (MCP + Gemini) | 1.1.2 |
| Angular + Bootstrap | 21 / 5 |

## 2. Architecture technique

![architecture](docs/screens/architecture.png)

| Module | Port | Rôle |
|---|---|---|
| `core-api` | - | commandes, événements, requêtes et DTO partagés |
| `discovery-service` | 8761 | Eureka : enregistrement et découverte |
| `config-service` | 8888 | Spring Cloud Config (profil native) |
| `gateway-service` | 9999 | Spring Cloud Gateway réactif |
| `beneficiary-service` | 8081 | bénéficiaires (CQRS / ES) + serveur MCP |
| `transfer-service` | 8082 | virements (CQRS / ES) + serveur MCP |
| `chat-bot-service` | 8083 | assistant Spring AI, client MCP |
| `frontend` | 4200 | Angular + Bootstrap |
| Axon Server | 8024 / 8124 | Event Store + bus de commandes, événements et requêtes |

Chaque service métier est découpé en une partie **commande** (contrôleur REST + agrégat Axon) qui publie des événements, et une partie **lecture** (projection JPA/H2 + query handlers).
Le service des virements vérifie l'existence d'un bénéficiaire en envoyant une requête `GetBeneficiaryByIdQuery` via Axon Server, sans appel REST direct.

**Diagramme de classes**

![diagramme de classes](docs/screens/diagramme-classes.png)

## 3. Service des bénéficiaires

Un bénéficiaire a un identifiant, un nom, un prénom, un RIB et un type de personne (`PHYSIQUE` ou `MORALE`).

- Commandes : `CreateBeneficiaryCommand`, `UpdateBeneficiaryCommand`, `DeleteBeneficiaryCommand`
- Événements : `BeneficiaryCreatedEvent`, `BeneficiaryUpdatedEvent`, `BeneficiaryDeletedEvent`
- Règles : nom et type obligatoires, prénom obligatoire pour une personne physique, **RIB valide**.
- La validation du RIB est simulée par une méthode privée de l'agrégat : 24 chiffres (banque 3 + ville 3 + compte 16 + clé 2), et le nombre complet doit être divisible par 97.

```java
private boolean simulerServiceValidationRib(String rib) {
    if (rib == null || !rib.matches("\\d{24}")) return false;
    return new BigInteger(rib).mod(BigInteger.valueOf(97)).intValue() == 0;
}
```

| Méthode | URL | Partie |
|---|---|---|
| POST | `/api/beneficiaries` | commande |
| PUT / DELETE | `/api/beneficiaries/{id}` | commande |
| GET | `/api/beneficiaries?keyword=` | lecture |
| GET | `/api/beneficiaries/{id}` | lecture |
| GET | `/api/beneficiaries/{id}/events` | historique de l'Event Store |

![tests beneficiaires](docs/screens/tests-beneficiaires.png)

## 4. Service des virements

Un virement a un identifiant, l'identifiant du bénéficiaire, le RIB débité, un montant, une description, une date, un type (`NORMAL` ou `INSTANTANE`) et un état.

Règles à la création :
- le bénéficiaire doit exister (requête Axon vers le service des bénéficiaires) ;
- le montant doit être **strictement supérieur à 100 DH** ;
- le solde du compte source doit couvrir le montant (méthode privée qui simule le solde : 500 DH pour un RIB qui finit par `00`, 50 000 DH sinon) ;
- un virement instantané est exécuté immédiatement.

Transitions d'état :

```
PENDING ──> EXECUTED
        ──> REJECTED   (avec un motif)
        ──> CANCELED
EXECUTED, REJECTED et CANCELED sont des états finaux
```

![tests virements](docs/screens/tests-virements.png)

![axon server](docs/screens/axon-server.png)

## 5. Assistant conversationnel (MCP)

Les deux services métier exposent un **serveur MCP** (Streamable HTTP sur `/mcp`) avec des outils qui n'utilisent que la partie lecture :

- bénéficiaires : `listerBeneficiaires`, `chercherBeneficiaire`, `rechercherBeneficiaires`
- virements : `listerVirements`, `chercherVirement`, `virementsDuBeneficiaire`, `virementsParEtat`

Le `chat-bot-service` est un client MCP connecté aux deux serveurs. Il utilise un `ChatClient` Spring AI avec Gemini et une mémoire de conversation.

![outils mcp](docs/screens/mcp-tools.png)

<p align="center">
  <img src="docs/screens/assistant.png" width="640"><br>
  <img src="docs/screens/assistant-lecture-seule.png" width="640">
</p>

## 6. Services techniques

- **discovery-service** : Eureka Server, tous les services s'y enregistrent.
- **config-service** : configuration centralisée dans `config-service/src/main/resources/config` (Eureka, Axon Server, ports, routes de la gateway).
- **gateway-service** : routes `/api/beneficiaries/**`, `/api/transfers/**`, `/api/chat/**` vers les services (`lb://`), plus le CORS.

![eureka](docs/screens/eureka.png)

## 7. Interface web

Angular 21 avec Bootstrap 5. Trois pages : bénéficiaires, virements, assistant. Toutes les requêtes passent par la gateway.

![beneficiaires](docs/screens/beneficiaires.png)

![rib invalide](docs/screens/rib-invalide.png)

![virements](docs/screens/virements.png)

## 8. DevOps

- Un `Dockerfile` par micro-service et pour le frontend (build Node puis Nginx).
- `docker-compose.yml` : Axon Server, les 6 services et le frontend.
- GitHub Actions (`.github/workflows/ci.yml`) : build et tests Maven, build Angular, puis construction et push des images Docker sur GHCR.

![docker](docs/screens/docker.png)

## 9. Sécurité

La solution repose sur **OAuth2 / OpenID Connect** avec **Keycloak** comme serveur d'identité, et sur une gateway qui joue le rôle de **resource server JWT**.
Elle est implémentée dans le projet avec le profil Spring `secure` (service `gateway-secure`, port 9998) ; la gateway normale (port 9999) reste ouverte pour le développement.

### Authentification

- Keycloak (service `keycloak` du `docker-compose.yml`, port 8080) importe le realm `ebank` depuis `keycloak/realm-ebank.json`.
- Client public `ebank-web` : flux *Authorization Code + PKCE* (S256) pour le web et le mobile, *direct access grant* activé pour les tests.
- Rôles du realm : `CLIENT` et `AGENT`. Utilisateurs de test : `mustapha` (CLIENT) et `agent1` (AGENT), mot de passe identique au nom.
- Access token JWT de 5 minutes, signé par Keycloak.

![keycloak](docs/screens/keycloak-users.png)

### Contrôle des accès

La gateway vérifie la signature du JWT avec les clés publiques de Keycloak (JWKS) et transforme les rôles `realm_access.roles` en autorités Spring Security (`gateway-service/.../security/SecurityConfig.java`) :

```java
.authorizeExchange(ex -> ex
        .pathMatchers(HttpMethod.OPTIONS).permitAll()
        // seul un agent de la banque peut executer ou rejeter un virement
        .pathMatchers(HttpMethod.PUT, "/api/transfers/*/execute", "/api/transfers/*/reject").hasRole("AGENT")
        .pathMatchers("/api/**").hasAnyRole("CLIENT", "AGENT")
        .anyExchange().authenticated())
.oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakRoles())))
```

| Test sur la gateway sécurisée (:9998) | Résultat |
|---|---|
| `GET /api/beneficiaries` sans token | **401** |
| `GET /api/beneficiaries` avec un faux token | **401** |
| `GET /api/beneficiaries` avec le token de `mustapha` (CLIENT) | **200** |
| `PUT /api/transfers/{id}/execute` par `mustapha` (CLIENT) | **403** |
| `PUT /api/transfers/{id}/execute` par `agent1` (AGENT) | **200** |

![tests securite](docs/screens/securite.png)

Pour tester :

```
docker compose up -d keycloak gateway-secure
curl -X POST http://localhost:8080/realms/ebank/protocol/openid-connect/token \
     -d grant_type=password -d client_id=ebank-web -d username=mustapha -d password=mustapha
curl -H "Authorization: Bearer <access_token>" http://localhost:9998/api/beneficiaries
```

### Protection des communications (proposition)

- **HTTPS / TLS** entre les clients et la gateway ; seuls la gateway, Keycloak et le frontend sont exposés, les autres services restent dans un réseau privé.
- **mTLS** entre les micro-services (certificats par service, ou service mesh Istio / Linkerd sur Kubernetes).
- **Axon Server** : TLS sur gRPC et contrôle d'accès par token d'application, mode développement désactivé.
- Chaque service vérifie aussi le JWT relayé par la gateway (*defense in depth*) ; le chatbot appelle les outils MCP avec le token de l'utilisateur.
- Secrets hors du code (variables d'environnement, Kubernetes Secrets, Vault), limitation du débit sur la gateway.
- L'Event Store sert de journal d'audit complet et non modifiable de toutes les opérations.

## 10. Lancer le projet

Avec Docker :

```
mvnw clean package
docker compose up -d --build
```

L'assistant a besoin de la variable d'environnement `GEMINI_API_KEY`.

En local : `scripts/start-all.ps1` (Axon Server en Docker + tous les services), puis `npm start` dans `frontend`.

Les fichiers `http/beneficiaries.http` et `http/transfers.http` contiennent des requêtes prêtes à l'emploi. RIB valides pour tester : `007780000123456789012396`, `230780000987654321098751`.
