# Progression illustrée par commit

Chaque commit de l'historique est associé à une capture de la fonctionnalité et à une capture du test correspondant. Les captures de l'application sont prises dans le navigateur (Chromium) sur le système lancé avec Docker ; les vues techniques sont des rendus lisibles des données réellement collectées (rapports Surefire, Eureka, Config Server, `docker stats`, `scripts/smoke.py`).

**Résultats :** 24 tests Java, 0 échec ; parcours de bout en bout **8/8 scénarios** réussis à travers la Gateway, Keycloak, Axon Server, MySQL et Kafka.

| Étape | Commit | Fonctionnalité | Captures |
|---|---|---|---|
| 01 | `86d0c9e` | Fondations Maven multi-modules | [Fiche](./01.md) · [Fonctionnalité](images/01-function.png) · [Test](images/01-test.png) |
| 02 | `f2e77c9` | Messages du domaine client | [Fiche](./02.md) · [Fonctionnalité](images/02-function.png) · [Test](images/02-test.png) |
| 03 | `b05644e` | Messages du domaine inventaire | [Fiche](./03.md) · [Fonctionnalité](images/03-function.png) · [Test](images/03-test.png) |
| 04 | `4732cf8` | Messages du domaine commande et cycle de vie | [Fiche](./04.md) · [Fonctionnalité](images/04-function.png) · [Test](images/04-test.png) |
| 05 | `098ba24` | Sécurité OAuth2 / JWT commune | [Fiche](./05.md) · [Fonctionnalité](images/05-function.png) · [Test](images/05-test.png) |
| 06 | `5431c5b` | Customer-Service en CQRS et Event Sourcing | [Fiche](./06.md) · [Fonctionnalité](images/06-function.png) · [Test](images/06-test.png) |
| 07 | `7f617e7` | Agrégats catégorie et produit | [Fiche](./07.md) · [Fonctionnalité](images/07-function.png) · [Test](images/07-test.png) |
| 08 | `b8bbbcb` | Projection MySQL de l'inventaire | [Fiche](./08.md) · [Fonctionnalité](images/08-function.png) · [Test](images/08-test.png) |
| 09 | `398a921` | Agrégat commande et contrôleur d'écriture | [Fiche](./09.md) · [Fonctionnalité](images/09-function.png) · [Test](images/09-test.png) |
| 10 | `0fad472` | Saga de réservation du stock | [Fiche](./10.md) · [Fonctionnalité](images/10-function.png) · [Test](images/10-test.png) |
| 11 | `efa1106` | Projection des commandes et publication Kafka | [Fiche](./11.md) · [Fonctionnalité](images/11-function.png) · [Test](images/11-test.png) |
| 12 | `31e5545` | Config Service et annuaire Eureka | [Fiche](./12.md) · [Fonctionnalité](images/12-function.png) · [Test](images/12-test.png) |
| 13 | `8038f5a` | Gateway sécurisée et routage | [Fiche](./13.md) · [Fonctionnalité](images/13-function.png) · [Test](images/13-test.png) |
| 14 | `8dd8b2f` | Analytics temps réel Kafka Streams | [Fiche](./14.md) · [Fonctionnalité](images/14-function.png) · [Test](images/14-test.png) |
| 15 | `4a1edcd` | Realm Keycloak ecom-realm | [Fiche](./15.md) · [Fonctionnalité](images/15-function.png) · [Test](images/15-test.png) |
| 16 | `3dbd9ea` | Frontend React sécurisé par Keycloak | [Fiche](./16.md) · [Fonctionnalité](images/16-function.png) · [Test](images/16-test.png) |
| 17 | `d191f48` | Docker Compose du système complet | [Fiche](./17.md) · [Fonctionnalité](images/17-function.png) · [Test](images/17-test.png) |
| 18 | `af0acee` | Rapport d'examen | [Fiche](./18.md) · [Fonctionnalité](images/18-function.png) · [Test](images/18-test.png) |
| 19 | `9860185` | Mémoire des JVM sur un poste de 8 Go | [Fiche](./19.md) · [Fonctionnalité](images/19-function.png) · [Test](images/19-test.png) |
| 20 | `32e4d87` | Thème bleu du frontend | [Fiche](./20.md) · [Fonctionnalité](images/20-function.png) · [Test](images/20-test.png) |
| 21 | `e72a10d` | Customer-Service : Command et Query séparés | [Fiche](./21.md) · [Fonctionnalité](images/21-function.png) · [Test](images/21-test.png) |
| 22 | `16232dc` | Inventory-Service : Command et Query séparés | [Fiche](./22.md) · [Fonctionnalité](images/22-function.png) · [Test](images/22-test.png) |
| 23 | `02bf923` | Order-Service : Command et Query séparés | [Fiche](./23.md) · [Fonctionnalité](images/23-function.png) · [Test](images/23-test.png) |
| 24 | `7304a10` | Démarrage progressif et healthchecks CQRS | [Fiche](./24.md) · [Fonctionnalité](images/24-function.png) · [Test](images/24-test.png) |
| 25 | `96d1890` | Connecteur Axon Server 2026.0.0 | [Fiche](./25.md) · [Fonctionnalité](images/25-function.png) · [Test](images/25-test.png) |
| 26 | `1077a49` | Réponses de liste typées | [Fiche](./26.md) · [Fonctionnalité](images/26-function.png) · [Test](images/26-test.png) |
| 27 | `ab8f5bb` | Scripts de démonstration et de vérification | [Fiche](./27.md) · [Fonctionnalité](images/27-function.png) · [Test](images/27-test.png) |
| 28 | `ce commit` | Captures et documentation | [Fiche](./28.md) · [Fonctionnalité](images/28-function.png) · [Test](images/28-test.png) |

Collecte réalisée le 2026-12-07 sur la version finale ; les dates des commits sont celles de l'historique.
