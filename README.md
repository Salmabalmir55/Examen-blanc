# Examen Systèmes Distribués – Gestion de commandes en micro-services (Event Sourcing + CQRS)

**Auteure : Salma BALMIR** – étudiante en 2ème année Master SDIA – ENSET Mohammedia – Module Systèmes Distribués (Pr Mohamed YOUSSFI)

Système distribué de gestion de commandes de produits appartenant à des clients, construit avec une architecture
pilotée par les événements qui respecte les patterns **Event Sourcing** et **CQRS**.

| Brique | Technologie |
|---|---|
| Micro-services | Spring Boot 3.4.4, Java 17 |
| Event Sourcing / CQRS | Axon Framework 4.13.2 + Axon Server (event store, bus de commandes, d'événements et de requêtes) |
| Modèles de lecture | MySQL 8 (une base par micro-service) |
| Streaming | Apache Kafka 3.9 (KRaft) + Kafka Streams |
| Services techniques | Spring Cloud 2024.0.3 : Config Server, Eureka, Gateway |
| Sécurité | Keycloak 26 (OAuth2 / OpenID Connect), jetons JWT |
| Frontend | React 18 + Vite + Bootstrap + keycloak-js |
| Déploiement | Docker / Docker Compose |

---

## Aperçu de l'application

Captures réalisées sur le système complet lancé avec Docker (17 conteneurs), à travers la Gateway et Keycloak.

| | |
|---|---|
| **Connexion OIDC (Keycloak, Authorization Code + PKCE)** | **Commandes** : statuts, lignes, remises et totaux |
| ![Connexion Keycloak](docs/images/keycloak-login.png) | ![Commandes](docs/images/orders.png) |
| **Analytics temps réel** : fenêtres de 5 secondes (Kafka Streams) | **Journal d'événements** d'une commande (Event Sourcing) |
| ![Analytics](docs/images/analytics.png) | ![Événements d'une commande](docs/images/order-events.png) |
| **Inventaire** : produits, états et stocks | **Clients** |
| ![Inventaire](docs/images/inventory.png) | ![Clients](docs/images/customers.png) |
| **Formulaire de commande** (prix lu côté serveur) | **Vue mobile** (390 px) |
| ![Formulaire](docs/images/order-form.png) | <img src="docs/images/mobile-orders.png" width="260"> |
| **Rôle USER** : lecture seule, pas de boutons d'écriture | **Eureka** : 8 applications enregistrées |
| ![Inventaire USER](docs/images/inventory-user.png) | ![Eureka](docs/images/eureka.png) |
| **Console Axon Server** | **Swagger** de la partie requête d'Order-Service |
| ![Axon Server](docs/images/axon-console.png) | ![Swagger](docs/images/swagger-order-query.png) |


---

## Sommaire

1. [Architecture technique](#1-architecture-technique)
2. [Diagramme de classes global](#2-diagramme-de-classes-global)
3. [Déploiement d'Axon Server et de Kafka](#3-déploiement-daxon-server-et-de-kafka)
4. [Customer-Service](#4-customer-service)
5. [Inventory-Service](#5-inventory-service)
6. [Order-Service](#6-order-service)
7. [Services techniques : Gateway, Eureka, Config](#7-services-techniques--gateway-eureka-config)
8. [Analytics temps réel avec Kafka Streams](#8-analytics-temps-réel-avec-kafka-streams)
9. [Frontend React](#9-frontend-react)
10. [Sécurité OAuth2 / OIDC avec Keycloak](#10-sécurité-oauth2--oidc-avec-keycloak)
11. [Déploiement docker-compose](#11-déploiement-docker-compose)
12. [Tests](#12-tests)

---

## Organisation du projet

```
.
├── common-api          # langage commun : commandes, événements, requêtes, DTO (records Java)
├── service-common      # auto-configuration partagée : sécurité JWT Keycloak, erreurs HTTP, OpenAPI
├── config-service      # Spring Cloud Config Server (port 8888)
├── config-repo         # fichiers de configuration servis par le Config Service
├── discovery-service   # Eureka Server (port 8761)
├── gateway-service             # Spring Cloud Gateway (port 9999)
├── customer-command-service    # clients, partie commande            (port 8081)
├── customer-query-service      # clients, partie requête             (port 8091)
├── inventory-command-service   # catégories/produits, partie commande (port 8082)
├── inventory-query-service     # catégories/produits, partie requête  (port 8092)
├── order-command-service       # commandes, partie commande + saga    (port 8083)
├── order-query-service         # commandes, partie requête + Kafka    (port 8093)
├── analytics-service           # Kafka Streams                        (port 8084)
├── frontend                    # React + Keycloak                     (port 3000)
├── keycloak                    # realm ecom-realm importé au démarrage
├── scripts                     # démarrage progressif, jeu de démo, vérification de bout en bout
├── docs                        # captures de l'application et progression illustrée par commit
└── docker-compose.yml
```

Chaque micro-service fonctionnel est découplé en **deux applications Spring Boot indépendantes**, déployées
dans deux conteneurs distincts et enregistrées séparément dans Eureka :

- **partie commande** (`*-command-service`) : contrôleur d'écriture → `CommandGateway` → **agrégat event-sourcé**
  (`@Aggregate`) → événements stockés dans Axon Server. Aucune base de lecture ;
- **partie requête** (`*-query-service`) : **projection** (`@EventHandler`) → tables MySQL → **gestionnaire de
  requêtes** (`@QueryHandler`) → contrôleur de lecture via `QueryGateway`.

Les deux parties ne partagent aucun modèle ni aucune base : la seule chose qui les relie est le flux d'événements
d'Axon Server. On peut arrêter la partie requête sans empêcher les écritures ; au redémarrage, la projection
reprend là où son jeton de suivi s'était arrêté.

---

## 1. Architecture technique

```mermaid
flowchart LR
    U([Navigateur]) -->|OIDC login<br/>Authorization Code + PKCE| KC[Keycloak<br/>:8180]
    U -->|SPA| FE[Frontend React<br/>:3000]
    FE -->|REST + Bearer JWT| GW[Gateway<br/>:9999]

    GW -->|lb://| CS
    GW -->|lb://| IS
    GW -->|lb://| OS
    GW -->|lb://| AS

    subgraph Services techniques
        CFG[Config Service<br/>:8888] --- REPO[(config-repo)]
        EUR[Eureka<br/>:8761]
    end

    subgraph CS[Customer-Service]
        CSC[customer-command-service :8081<br/>CustomerAggregate]
        CSQ[customer-query-service :8091<br/>Projection + QueryHandler]
    end
    subgraph IS[Inventory-Service]
        ISC[inventory-command-service :8082<br/>Category/ProductAggregate]
        ISQ[inventory-query-service :8092<br/>Projection + QueryHandler]
    end
    subgraph OS[Order-Service]
        OSC[order-command-service :8083<br/>OrderAggregate + Saga]
        OSQ[order-query-service :8093<br/>Projection + QueryHandler]
        OSK[Publisher Kafka]
    end
    subgraph AS[Analytics-Service :8084]
        KS[Kafka Streams<br/>fenêtres 5 s]
    end

    AX{{Axon Server<br/>Event Store<br/>Command/Event/Query Bus<br/>:8124}}
    CSC & ISC & OSC <-->|commandes / événements| AX
    AX -->|événements| CSQ & ISQ & OSQ & OSK
    OSC <-->|requêtes distribuées| AX

    CSQ --> DB1[(MySQL<br/>customer_db)]
    ISQ --> DB2[(MySQL<br/>inventory_db)]
    OSQ --> DB3[(MySQL<br/>order_db)]
    OSC --> DB4[(MySQL<br/>order_command_db<br/>sagas + jetons)]

    OSK -->|topic orders| K[[Kafka]]
    K --> KS -->|topic order-stats| K

    CS & IS & OS & AS & GW -. configuration .-> CFG
    CS & IS & OS & AS & GW -. enregistrement .-> EUR
    CS & IS & OS & AS & GW -. clés publiques JWK .-> KC
```

### Flux d'une commande client

```mermaid
sequenceDiagram
    autonumber
    participant F as Frontend
    participant G as Gateway
    participant O as order-command-service
    participant AX as Axon Server
    participant C as customer-query-service
    participant I as inventory (command + query)
    participant S as OrderProcessingSaga
    participant K as Kafka / Analytics

    F->>G: POST /order-service/commands/orders (JWT)
    G->>O: relai (jeton vérifié)
    O->>AX: GetCustomerByIdQuery
    AX->>C: requête routée
    C-->>O: CustomerDTO
    O->>AX: GetProductByIdQuery (par ligne)
    AX->>I: requête routée
    I-->>O: ProductDTO (nom, prix)
    O->>AX: CreateOrderCommand → OrderAggregate → OrderCreatedEvent
    AX-->>S: OrderCreatedEvent (démarre la saga)
    S->>AX: DecreaseProductStockCommand (par ligne)
    AX->>I: ProductAggregate → ProductStockDecreasedEvent
    alt stock suffisant pour toutes les lignes
        S->>AX: ChangeOrderStatusCommand(ACTIVEE)
    else une ligne échoue
        S->>AX: IncreaseProductStockCommand (compensation)
        S->>AX: ChangeOrderStatusCommand(ABANDONNEE)
    end
    AX-->>K: OrderCreatedEvent → topic orders → fenêtres de 5 s
```

**Choix d'architecture**

- **Axon Server** est à la fois l'event store (source de vérité de l'Event Sourcing) et le routeur des commandes,
  événements et requêtes entre les micro-services. Order-Service interroge ainsi Customer-Service et
  Inventory-Service **sans couplage HTTP** : il envoie une requête Axon (`GetCustomerByIdQuery`, `GetProductByIdQuery`).
- La **saga** `OrderProcessingSaga` implémente une transaction distribuée entre Order-Service et Inventory-Service
  avec **compensation** (restitution du stock).
- **Kafka** sert au streaming analytique : un groupe de traitement Axon dédié (`kafka-publisher`) republie chaque
  commande créée sur le topic `orders`, consommé par Kafka Streams.
- Chaque partie requête possède **sa propre base** MySQL (modèle de lecture) : `customer_db`, `inventory_db`,
  `order_db`. La partie commande d'Order-Service a une base séparée, `order_command_db`, qui ne contient que l'état
  de la saga et les jetons de suivi d'Axon (pour ne jamais rejouer une réservation de stock après un redémarrage).

---

## 2. Diagramme de classes global

```mermaid
classDiagram
    direction LR

    class Customer {
        String id
        String name
        String address
        String email
        String phone
    }

    class Category {
        String id
        String name
        String description
    }
    class Product {
        String id
        String name
        double price
        int quantity
        ProductState state
    }
    class ProductState {
        <<enumeration>>
        DISPONIBLE
        RUPTURE
        PRODUCTION
        ABANDON
    }

    class Order {
        String id
        LocalDate orderDate
        LocalDate deliveryDate
        String deliveryAddress
        OrderStatus status
        String statusReason
        double total
        String customerId
        String customerName
    }
    class OrderLine {
        String id
        String productId
        String productName
        int quantity
        double unitPrice
        double discount
        double amount
    }
    class OrderStatus {
        <<enumeration>>
        CREEE
        ACTIVEE
        ABANDONNEE
        EN_PREPARATION
        EXPEDIEE
        LIVREE
        +canMoveTo(OrderStatus) boolean
    }

    Category "1" --> "*" Product : contient
    Product --> ProductState
    Order "1" *-- "1..*" OrderLine : lignes
    Order --> OrderStatus
    Order ..> Customer : customerId (autre micro-service)
    OrderLine ..> Product : productId (autre micro-service)

    class CustomerAggregate {
        <<Aggregate>>
        +CustomerAggregate(CreateCustomerCommand)
        +handle(UpdateCustomerCommand)
    }
    class CategoryAggregate {
        <<Aggregate>>
        +CategoryAggregate(CreateCategoryCommand)
        +handle(UpdateCategoryCommand)
    }
    class ProductAggregate {
        <<Aggregate>>
        +ProductAggregate(CreateProductCommand)
        +handle(UpdateProductCommand)
        +handle(IncreaseProductStockCommand)
        +handle(DecreaseProductStockCommand)
        +handle(ChangeProductStateCommand)
    }
    class OrderAggregate {
        <<Aggregate>>
        +OrderAggregate(CreateOrderCommand)
        +handle(ChangeOrderStatusCommand)
    }
    class OrderProcessingSaga {
        <<Saga>>
        List~ReservedStock~ reservedStocks
        +on(OrderCreatedEvent)
        +on(OrderStatusChangedEvent)
    }
    CustomerAggregate ..> Customer : projeté en
    CategoryAggregate ..> Category : projeté en
    ProductAggregate ..> Product : projeté en
    OrderAggregate ..> Order : projeté en
    OrderProcessingSaga ..> ProductAggregate : Decrease/IncreaseProductStockCommand
    OrderProcessingSaga ..> OrderAggregate : ChangeOrderStatusCommand
```

Les classes du haut sont les **modèles de lecture** (entités JPA, partie Query) ; celles du bas sont les
**modèles d'écriture** (agrégats event-sourcés, partie Command). Les liens entre micro-services passent par
des identifiants, jamais par des clés étrangères.

### Messages (module `common-api`)

| Domaine | Commandes | Événements | Requêtes |
|---|---|---|---|
| Client | `CreateCustomerCommand`, `UpdateCustomerCommand` | `CustomerCreatedEvent`, `CustomerUpdatedEvent` | `GetAllCustomersQuery`, `GetCustomerByIdQuery` |
| Catégorie | `CreateCategoryCommand`, `UpdateCategoryCommand` | `CategoryCreatedEvent`, `CategoryUpdatedEvent` | `GetAllCategoriesQuery`, `GetCategoryByIdQuery` |
| Produit | `CreateProductCommand`, `UpdateProductCommand`, `IncreaseProductStockCommand`, `DecreaseProductStockCommand`, `ChangeProductStateCommand` | `ProductCreatedEvent`, `ProductUpdatedEvent`, `ProductStockIncreasedEvent`, `ProductStockDecreasedEvent`, `ProductStateChangedEvent` | `GetAllProductsQuery`, `GetProductByIdQuery`, `GetProductsByCategoryQuery` |
| Commande | `CreateOrderCommand`, `ChangeOrderStatusCommand` | `OrderCreatedEvent`, `OrderStatusChangedEvent` | `GetAllOrdersQuery`, `GetOrderByIdQuery`, `GetOrdersByCustomerQuery` |

---

## 3. Déploiement d'Axon Server et de Kafka

Les deux brokers sont déployés par `docker-compose.yml` :

- **Axon Server** (`axoniq/axonserver`) en mode standalone/développement : console web sur
  <http://localhost:8024>, connexion gRPC des applications sur `localhost:8124`. Les services s'y connectent via
  `axon.axonserver.servers=${AXON_SERVER:localhost:8124}` (fichier `config-repo/application.yml`).
- **Kafka** (`apache/kafka:3.9.0`) en mode **KRaft** (sans ZooKeeper), avec deux listeners :
  `kafka:29092` pour les conteneurs et `localhost:9092` pour le poste de développement.
  Les topics `orders` et `order-stats` sont créés au démarrage par les services (beans `NewTopic`).

```bash
docker compose up -d axonserver kafka mysql keycloak
```

**Licence d'Axon Server.** L'image est figée sur `axoniq/axonserver:2026.1.8` (version validée par `scripts/smoke.py`).
Sans licence enregistrée, Axon Server démarre en mode d'essai et s'arrête seul après **12 heures**
(`Shutdown scheduled at ...` dans son journal). Le journal d'événements est conservé dans les volumes et le conteneur
a la politique `restart: unless-stopped` : il redémarre aussitôt (vérifié en envoyant un `SIGTERM` au conteneur) et
les applications se reconnectent d'elles-mêmes. Pour supprimer cette limite, enregistrer une licence sur
<https://platform.axoniq.io>.

---

## 4. Customer-Service

Deux applications : `customer-command-service` (port 8081) et `customer-query-service` (port 8091).

| Partie | Classe | Rôle |
|---|---|---|
| Commande | `CustomerAggregate` | valide le nom et l'email, émet `CustomerCreatedEvent` / `CustomerUpdatedEvent` |
| Commande | `CustomerCommandController` | `POST /commands/customers`, `PUT /commands/customers/{id}`, `GET /commands/customers/{id}/events` |
| Requête | `CustomerProjection` | met à jour la table `customer` (groupe `customer-projection`, `@ResetHandler` pour le rejeu) |
| Requête | `CustomerQueryHandler` | répond à `GetAllCustomersQuery` et `GetCustomerByIdQuery` (aussi pour Order-Service) |
| Requête | `CustomerQueryController` | `GET /queries/customers`, `GET /queries/customers/{id}` |

L'endpoint `/commands/customers/{id}/events` lit le **journal d'événements** de l'agrégat dans l'event store :
c'est la preuve de l'Event Sourcing (l'état est reconstruit en rejouant ces événements).

---

## 5. Inventory-Service

Deux applications : `inventory-command-service` (port 8082) et `inventory-query-service` (port 8092).
Deux agrégats : `CategoryAggregate` et `ProductAggregate`. Règles métier portées par `ProductAggregate` :

- le stock ne devient jamais négatif (`Stock insuffisant`) ;
- un produit `ABANDON` ou `PRODUCTION` ne peut pas être commandé ;
- quand le stock tombe à 0, le produit passe automatiquement en `RUPTURE` ;
- un réapprovisionnement d'un produit en `RUPTURE` le rend `DISPONIBLE` ;
- un produit sans stock ne peut pas être déclaré `DISPONIBLE`.

| Endpoint | Description |
|---|---|
| `POST /commands/categories`, `PUT /commands/categories/{id}` | créer / modifier une catégorie |
| `POST /commands/products`, `PUT /commands/products/{id}` | créer / modifier un produit (la catégorie doit exister) |
| `POST /commands/products/{id}/stock` | entrée en stock |
| `PUT /commands/products/{id}/state` | changer l'état |
| `GET /commands/products/{id}/events` | journal d'événements |
| `GET /queries/categories`, `/queries/categories/{id}`, `/queries/categories/{id}/products` | lecture des catégories |
| `GET /queries/products`, `/queries/products/{id}` | lecture des produits |

---

## 6. Order-Service

Deux applications : `order-command-service` (port 8083 : agrégat, contrôleur d'écriture, saga) et
`order-query-service` (port 8093 : projection, gestionnaire de requêtes, publication Kafka).

- **`OrderAggregate`** : une commande a au moins une ligne, des quantités positives, une remise entre 0 et 100 %,
  une date de livraison non passée ; le statut suit la machine à états d'`OrderStatus` :

```mermaid
stateDiagram-v2
    [*] --> CREEE
    CREEE --> ACTIVEE : stock réservé (saga)
    CREEE --> ABANDONNEE : stock insuffisant (saga)
    ACTIVEE --> EN_PREPARATION
    ACTIVEE --> ABANDONNEE
    EN_PREPARATION --> EXPEDIEE
    EN_PREPARATION --> ABANDONNEE
    EXPEDIEE --> LIVREE
    LIVREE --> [*]
    ABANDONNEE --> [*]
```

- **`OrderCommandController`** : avant d'envoyer `CreateOrderCommand`, il interroge Customer-Service et
  Inventory-Service **par le bus de requêtes d'Axon Server** pour vérifier le client et lire le nom et le prix
  unitaire de chaque produit (le prix n'est jamais fourni par le client).
- **`OrderProcessingSaga`** : réserve le stock de chaque ligne, active la commande, ou compense et l'abandonne ;
  si une commande active est abandonnée plus tard, la saga restitue le stock.
- **`OrderProjection`** / **`OrderQueryHandler`** : tables `orders` et `order_line`.
- **`OrderKafkaPublisher`** : publie un `OrderPlacedMessage` JSON sur le topic `orders`.

| Endpoint | Description |
|---|---|
| `POST /commands/orders` | passer une commande (`{customerId, deliveryDate, deliveryAddress, lines:[{productId, quantity, discount}]}`) |
| `PUT /commands/orders/{id}/status` | changer le statut (`{status, reason}`) |
| `GET /commands/orders/{id}/events` | journal d'événements |
| `GET /queries/orders`, `/queries/orders/{id}`, `/queries/orders/customer/{customerId}` | lecture |

---

## 7. Services techniques : Gateway, Eureka, Config

- **Config Service** (`config-service`, port 8888) : Spring Cloud Config Server en profil `native`, qui sert le
  dossier [`config-repo`](config-repo) :
  - `application.yml` : configuration commune (Eureka, Axon Server et sérialisation Jackson, JPA, Kafka, JWK Keycloak) ;
  - `customer-query-service.yml`, `inventory-query-service.yml`, `order-query-service.yml` : datasource MySQL de
    chaque partie requête ; `order-query-service.yml` configure aussi le producteur Kafka ;
  - `order-command-service.yml` : base des sagas et droit d'écriture du rôle USER sur `/commands/orders` ;
  - `analytics-service.yml` : configuration Kafka Streams ;
  - `gateway-service.yml` : routes et CORS.

  Les valeurs dépendant de l'environnement sont des variables (`${DB_HOST:localhost}`, `${AXON_SERVER:localhost:8124}`…)
  résolues par chaque service : la même configuration sert en local et dans Docker.
- **Discovery Service** (`discovery-service`, port 8761) : Eureka Server ; tableau de bord sur <http://localhost:8761>.
- **Gateway** (`gateway-service`, port 9999) : routes `lb://` résolues par Eureka.

La Gateway aiguille chaque requête vers la partie commande ou la partie requête selon son chemin : le frontend
garde une adresse par micro-service fonctionnel.

| Préfixe Gateway | Application |
|---|---|
| `/customer-service/commands/**` | customer-command-service |
| `/customer-service/queries/**` | customer-query-service |
| `/inventory-service/commands/**` | inventory-command-service |
| `/inventory-service/queries/**` | inventory-query-service |
| `/order-service/commands/**` | order-command-service |
| `/order-service/queries/**` | order-query-service |
| `/analytics-service/**` | analytics-service |

Exemple : `GET http://localhost:9999/inventory-service/queries/products`.

---

## 8. Analytics temps réel avec Kafka Streams

Le micro-service `analytics-service` consomme le topic `orders` et calcule, sur des **fenêtres basculantes de
5 secondes**, le **nombre** et le **montant total** des commandes (`OrderAnalyticsTopology`) :

```java
builder.stream(inputTopic, Consumed.with(Serdes.String(), orderSerde))
       .groupBy((key, order) -> "ALL", Grouped.with(Serdes.String(), orderSerde))
       .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
       .aggregate(OrderStats::new,
                  (key, order, stats) -> stats.add(order.total()),
                  Materialized.as("order-stats-store"))
       .toStream()
       .map((window, stats) -> KeyValue.pair(window.key(),
               WindowedOrderStats.of(window.window().startTime(), window.window().endTime(), stats)))
       .to("order-stats");
```

- les résultats sont publiés sur le topic `order-stats` ;
- le state store fenêtré `order-stats-store` est interrogé en direct (*interactive queries*) :
  - `GET /analytics/stats?seconds=60` : fenêtres des 60 dernières secondes ;
  - `GET /analytics/stats/current` : fenêtre courante.

Le test `OrderAnalyticsTopologyTest` (avec `TopologyTestDriver`) vérifie que 3 commandes reçues entre 0 s et 4 s
tombent dans la même fenêtre (nombre 3, total 175,50) et qu'une commande à 6 s ouvre une nouvelle fenêtre.

---

## 9. Frontend React

Application React (Vite) dans [`frontend`](frontend), servie par Nginx dans Docker (<http://localhost:3000>).

| Page | Fonctionnalités |
|---|---|
| Clients | liste, création et modification (ADMIN), journal d'événements |
| Inventaire | catégories et produits, création (ADMIN), entrée en stock, changement d'état, journal d'événements |
| Commandes | formulaire multi-lignes (client, produits, quantités, remises, total estimé), liste avec statut, boutons de transition (ADMIN), journal d'événements |
| Analytics temps réel | indicateurs et histogramme des fenêtres de 5 s, actualisés toutes les 2 s |

Toutes les requêtes passent par la Gateway avec l'en-tête `Authorization: Bearer <jwt>` (intercepteur Axios
qui rafraîchit le jeton avant expiration).

```bash
cd frontend
npm install
npm run dev        # http://localhost:3000
```

---

## 10. Sécurité OAuth2 / OIDC avec Keycloak

- **Keycloak** importe au démarrage le realm [`keycloak/ecom-realm.json`](keycloak/ecom-realm.json) :
  - rôles `USER` et `ADMIN` ;
  - client public `ecom-frontend` (Authorization Code + **PKCE S256**) ;
  - utilisateurs de démonstration : `admin1 / 1234` (ADMIN, USER) et `user1 / 1234` (USER).
- **Frontend** : `keycloak-js` impose la connexion (`login-required`) et fournit le jeton JWT.
- **Gateway** : serveur de ressources OAuth2 réactif, refuse toute requête sans jeton valide.
- **Micro-services** : chaque service est aussi serveur de ressources (défense en profondeur), grâce à
  l'auto-configuration partagée `service-common` :
  - `KeycloakJwtAuthenticationConverter` transforme `realm_access.roles` en autorités `ROLE_USER` / `ROLE_ADMIN` ;
  - lectures (`GET`) : USER ou ADMIN ; passage de commande (`POST /commands/orders`) : USER ou ADMIN ;
    toutes les autres écritures : ADMIN ;
  - Swagger UI (`/swagger-ui.html`) et Actuator restent publics.
- La signature des jetons est vérifiée avec les clés publiques de Keycloak (`jwk-set-uri`).
- `SECURITY_ENABLED=false` désactive la sécurité pour un test rapide sans Keycloak.

Obtenir un jeton en ligne de commande :

```bash
curl -s -X POST http://localhost:8180/realms/ecom-realm/protocol/openid-connect/token \
  -d grant_type=password -d client_id=ecom-frontend -d username=admin1 -d password=1234
```

---

## 11. Déploiement docker-compose

[`docker-compose.yml`](docker-compose.yml) déploie l'ensemble du système (17 conteneurs, projet `ecom-cqrs`) :

| Conteneur | Port | Rôle |
|---|---|---|
| mysql | 3306 | bases `customer_db`, `inventory_db`, `order_db`, `order_command_db` (créées automatiquement) |
| axonserver | 8024 / 8124 | event store et bus de messages |
| kafka | 9092 | broker KRaft |
| keycloak | 8180 | serveur d'identité |
| config-service | 8888 | configuration centralisée (monte `config-repo`) |
| discovery-service | 8761 | Eureka |
| gateway-service | 9999 | passerelle |
| customer-command-service / customer-query-service | 8081 / 8091 | clients |
| inventory-command-service / inventory-query-service | 8082 / 8092 | inventaire |
| order-command-service / order-query-service | 8083 / 8093 | commandes |
| analytics-service | 8084 | Kafka Streams |
| frontend | 3000 | application React |

L'ordre de démarrage est garanti par des `healthcheck` (MySQL, Kafka, Config, Eureka et les six applications
CQRS) et `depends_on`.

```bash
./mvnw clean package -DskipTests     # Windows : mvnw.cmd clean package -DskipTests
docker compose up -d --build
python scripts/wait-ready.py         # attend les 8 applications dans Eureka et les lectures via la Gateway
```

Sur un poste de 8 Go, démarrer plutôt par vagues : `bash scripts/start-docker.sh` (infrastructure, puis Config
et Eureka, puis les parties requête, puis les parties commande, puis Analytics, Gateway et frontend ; chaque vague
attend l'état `healthy` de la précédente). Les applications CQRS utilisent un heap de 144 Mo.

Jeu de démonstration et vérification de bout en bout, via les API réelles (Gateway + Keycloak) :

```bash
python scripts/seed-demo.py   # 2 catégories, 5 produits, 3 clients, 4 commandes
python scripts/smoke.py       # 8 scénarios, résultat dans docs/smoke-result.json
```

Puis ouvrir <http://localhost:3000> et se connecter avec `admin1 / 1234`.

Scénario de démonstration :

1. **Inventaire** : créer une catégorie puis deux produits (avec du stock).
2. **Clients** : créer un client.
3. **Commandes** : passer une commande ; après une seconde, elle passe à `ACTIVEE` (stock réservé par la saga).
4. Passer une commande dont la quantité dépasse le stock : elle passe à `ABANDONNEE` avec le motif.
5. **Analytics** : les commandes apparaissent dans les fenêtres de 5 secondes.
6. Bouton **Événements** : journal de l'event store de chaque agrégat ; console Axon Server : <http://localhost:8024>.

---

## 12. Tests

```bash
./mvnw test
```

| Module | Test | Ce qui est vérifié |
|---|---|---|
| service-common | `KeycloakJwtAuthenticationConverterTest` | conversion des rôles Keycloak en autorités Spring |
| customer-command-service | `CustomerAggregateTest` | création, modification, email invalide |
| inventory-command-service | `ProductAggregateTest` | sortie de stock, rupture automatique, stock insuffisant, produit abandonné, réapprovisionnement |
| order-command-service | `OrderAggregateTest` | création, total avec remise, validations, transitions de statut |
| order-command-service | `OrderProcessingSagaTest` | réservation du stock puis activation, restitution du stock à l'abandon, fin de saga |
| analytics-service | `OrderAnalyticsTopologyTest` | agrégation par fenêtres de 5 secondes et state store interrogeable |

Résultat : **24 tests, 0 échec**.

---

## À suivre ultérieurement

- **Capture Analytics** : refaire la capture de la page « Analytics temps réel » avec plusieurs fenêtres de 5 secondes
  remplies (rafales de commandes espacées de quelques secondes) sur une machine moins chargée.
- **Mémoire du déploiement** : les 17 conteneurs demandent beaucoup de mémoire. Sur un poste de 8 Go, limiter la
  machine virtuelle de Docker (`memory`, `swap` dans `.wslconfig`) et démarrer par vagues avec
  `bash scripts/start-docker.sh`.
