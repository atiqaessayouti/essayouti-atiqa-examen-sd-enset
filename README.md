# POC bancaire distribué

**Examen de systèmes distribués — ENSET Mohammedia**  
**Réalisé par :** ESSAYOUTI ATIQA — Master SDIA — 2026/2027

[![CI et déploiement POC](https://github.com/atiqaessayouti/essayouti-atiqa-examen-sd-enset/actions/workflows/ci.yml/badge.svg)](https://github.com/atiqaessayouti/essayouti-atiqa-examen-sd-enset/actions/workflows/ci.yml)

## 1. Présentation

Cette preuve de concept propose une application web responsive de gestion des bénéficiaires et des virements bancaires, ainsi qu'un assistant conversationnel en lecture seule. Elle repose sur une architecture microservices mettant en œuvre CQRS et Event Sourcing avec Axon Framework et Axon Server.

Le projet est destiné à la démonstration pédagogique : les comptes, les RIB et les soldes sont fictifs. Aucun transfert de fonds réel n'est réalisé.

## 2. Architecture technique

```mermaid
flowchart TD
    UI[Frontend React : 3000] --> GW[API Gateway : 8080]
    GW --> B[Beneficiaire Service : 8081]
    GW --> V[Virement Service : 8082]
    GW --> C[Chat Bot Service : 8083]
    GW -. découverte .-> E[Eureka : 8761]
    B -. enregistrement .-> E
    V -. enregistrement .-> E
    C -. enregistrement .-> E
    CFG[Config Server : 8888] -. configuration .-> GW
    CFG -. configuration .-> B
    CFG -. configuration .-> V
    CFG -. configuration .-> C
    B <-->|Commandes, queries, événements| A[Axon Server : 8124]
    V <-->|Commandes, queries, événements| A
    B --> HB[(H2 bénéficiaires)]
    V --> HV[(H2 virements)]
    C -->|MCP SSE : lecture| B
    C -->|MCP SSE : lecture| V
    C <-->|API compatible OpenAI| LLM[Groq - GPT OSS 20B]
```

| Composant | Responsabilité |
|---|---|
| `beneficiaire-service` | Gestion des bénéficiaires, validation du RIB, commandes et projections CQRS |
| `virement-service` | Création des virements, validation du montant et du solde simulé, transitions d'état |
| `chat-bot-service` | Assistant Spring AI, client MCP et appels au LLM Groq |
| `gateway-service` | Routage réactif des requêtes REST |
| `discovery-service` | Enregistrement et découverte Eureka |
| `config-service` | Configuration centralisée Spring Cloud Config |
| `frontend` | Interface React responsive |
| `axonserver` | Routage des messages et stockage des événements |

**Technologies :** Java 21, Maven multi-modules, Spring Boot 3.4.5, Spring Cloud 2024.0.2, Axon Framework 4.11.3, Axon Server 2024.2.4, Spring AI 1.0.0, MCP SSE, Groq, H2, React, Docker Compose et GitHub Actions.

## 3. Fonctionnalités et règles métier

### Bénéficiaires

- Création, consultation, modification et suppression.
- Types de personne : `PHYSIQUE`, `MORALE`.
- Pour le POC, validation simulée du RIB : 24 chiffres, non nul et divisible par 97.
- La suppression conserve l'historique des virements et des événements.

### Virements

- Création et consultation des virements normaux ou instantanés.
- Montant strictement supérieur à 100 DH, avec deux décimales au maximum.
- Solde simulé de 10 000 DH par demande ; aucun débit ou mécanisme de réservation réel.
- Vérification de l'existence du bénéficiaire par une query Axon distante.
- Date de création définie côté serveur. Le type instantané est un attribut de démonstration.

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> EXECUTED
    PENDING --> REJECTED
    PENDING --> CANCELED
    EXECUTED --> [*]
    REJECTED --> [*]
    CANCELED --> [*]
```

Les états `EXECUTED`, `REJECTED` et `CANCELED` sont terminaux. Les autres transitions sont refusées par le domaine.

### CQRS et Event Sourcing

Le côté écriture valide les commandes dans les agrégats et publie les événements métier dans Axon Server. Les projections mettent ensuite à jour les entités H2 utilisées par le côté lecture. Cette séparation implique une cohérence éventuelle : la lecture peut nécessiter une actualisation après une commande.

## 4. Installation et lancement

### Prérequis

- Docker Desktop démarré et Docker Compose.
- Git ; Java 21 et Maven 3.9+ pour les tests locaux.
- Node.js 22+ pour compiler React localement ; Python 3 pour les tests REST.
- Une clé API Groq pour les réponses conversationnelles (offre gratuite selon quota disponible).

```powershell
git clone https://github.com/atiqaessayouti/essayouti-atiqa-examen-sd-enset.git
cd essayouti-atiqa-examen-sd-enset
```

### Configuration de l'assistant

Créer une clé sur <https://console.groq.com/keys>. Si le fichier `.env` n'existe pas, le créer à partir du modèle :

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
notepad .env
```

Dans `.env`, renseigner les valeurs suivantes :

```dotenv
OPENAI_API_KEY=VOTRE_CLE_GROQ
OPENAI_MODEL=openai/gpt-oss-20b
```

Les noms historiques des variables `OPENAI_*` sont conservés pour la compatibilité avec Spring AI. Docker Compose configure l'URL `https://api.groq.com/openai`. Le fichier `.env` ne doit jamais être publié. Sans clé valide, les réponses LLM ne sont pas disponibles.

### Démarrage

```powershell
docker compose config --quiet
docker compose up -d --build --wait --wait-timeout 360
docker compose ps
```

Le premier build télécharge les dépendances et les images. Vérifier que les ports locaux ne sont pas déjà occupés par un autre projet. Si un service reste indisponible, consulter ses journaux avec `docker compose logs --tail=100 NOM_SERVICE`.

| Interface | Adresse locale |
|---|---|
| Application React | http://localhost:3000 |
| API Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Config Server | http://localhost:8888/beneficiaire-service/default |

Les services métier et le chatbot restent internes au réseau Docker. Le port gRPC Axon 8124 est utilisé sur ce réseau. Les ports publiés sont liés à localhost.

Pour arrêter le POC en conservant ses volumes : `docker compose down`. Ne pas ajouter `-v` si les événements et projections doivent être conservés.

## 5. API REST

Toutes les routes passent par la Gateway (`http://localhost:8080`).

| Méthode | Route | Corps de la requête |
|---|---|---|
| POST | `/api/beneficiaires` | nom, prenom, rib, type |
| GET | `/api/beneficiaires` | — |
| GET | `/api/beneficiaires/{id}` | — |
| PUT | `/api/beneficiaires/{id}` | nom, prenom, rib, type |
| DELETE | `/api/beneficiaires/{id}` | — |
| POST | `/api/virements` | beneficiaireId, ribCompteDebite, montant, description, type |
| GET | `/api/virements` | — |
| GET | `/api/virements/{id}` | — |
| PATCH | `/api/virements/{id}/etat` | etat |
| POST | `/api/chat` | message |

Les écritures réussies renvoient HTTP 202 et un identifiant selon le contrat de l'API. Les refus métier sont attendus en HTTP 400. Les lectures renvoient HTTP 200 lorsque les services et les projections sont disponibles.

Exemple de bénéficiaire fictif :

```json
{
  "nom": "Alami",
  "prenom": "Mohammed",
  "rib": "987654321098765432109821",
  "type": "PHYSIQUE"
}
```

## 6. Assistant conversationnel MCP

L'assistant Spring AI se connecte aux deux serveurs MCP des services métier via SSE (`/sse`, `/mcp/message`). Les outils exposent les queries de lecture ; aucune opération d'écriture bancaire n'est proposée à l'assistant.

```powershell
$body = @{message="Donne-moi le total des virements executes en DH, uniquement a partir des outils MCP."} | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/chat" -ContentType "application/json" -Body $body
```

Lors de la démonstration, le chatbot Groq a retourné un total correct de **1 500 DH** pour le virement exécuté. Une première réponse avait affiché une devise et une date incorrectes : les sorties du LLM doivent être contrôlées et ne constituent pas une source bancaire de référence.

## 7. Tests et résultats

### Commandes de validation

```powershell
mvn clean verify
curl.exe -i http://localhost:8080/api/beneficiaires
curl.exe -i http://localhost:8080/api/virements
```

Sur une instance de démonstration, le script suivant crée et modifie des données de test. Ne pas l'exécuter sur des données à conserver comme une preuve figée.

```powershell
python scripts/smoke.py
# Optionnel : inclure une requête conversationnelle avec une clé valide.
$env:TEST_CHAT='1'
python scripts/smoke.py
Remove-Item Env:TEST_CHAT
```

### Résultats observés le 7 décembre 2026

| Vérification | Résultat |
|---|---|
| Compilation Maven globale | BUILD SUCCESS |
| Tests unitaires bénéficiaires | 4 tests réussis, sans échec |
| Tests Maven du service virements | BUILD SUCCESS |
| API bénéficiaires et virements | HTTP 200 |
| Création d'un bénéficiaire valide | Réussie |
| RIB invalide | Refus métier |
| Création d'un virement de 1 500 DH | PENDING |
| Transition PENDING vers EXECUTED | Réussie |
| Montant de 100 DH | Refus côté formulaire |
| Montant de 150 000 DH | Refus côté métier : solde insuffisant |
| Event Store Axon | Événements des bénéficiaires et du virement visibles |
| Eureka | 4 applications enregistrées et UP |
| Docker Compose | 8 conteneurs actifs, 6 services Spring Boot healthy |
| MCP SSE | Endpoints des deux services accessibles |
| Assistant Groq | Total des virements exécutés : 1 500 DH |
| GitHub Actions | Workflow réussi sur le commit `ac9cce8` (3 min 25 s) |

Les captures originales et les explications détaillées sont conservées dans le rapport PDF remis séparément.

## 8. DevOps et corrections techniques

Le workflow [CI et déploiement POC](.github/workflows/ci.yml) est déclenché lors des pushes et pull requests. Il compile et teste les modules Java, compile React, construit les images Docker, lance un déploiement éphémère, exécute les tests REST et nettoie l'environnement CI.

Corrections réalisées lors de l'intégration :

- Libération des ports 8761 et 8888 occupés par un ancien projet.
- Alignement de Guava avec gRPC pour corriger l'incompatibilité au démarrage.
- Stabilisation d'Axon Server avec un hostname fixe et de nouveaux volumes de démonstration.
- Réponses CQRS typées pour conserver le type des éléments lors de la sérialisation Jackson.
- Migration vers Groq après épuisement des crédits OpenAI.

Le workflow vert observé correspond au commit `ac9cce8`, avant la validation conversationnelle Groq. Le lancement local a également utilisé des JAR corrigés copiés dans les conteneurs existants ; un rebuild complet après les dernières corrections reste à vérifier si aucun nouveau workflow ne le confirme.

## 9. Sécurité proposée

La sécurité constitue une proposition d'architecture, non une fonctionnalité de production déjà implémentée : OAuth2/OIDC, JWT vérifiés à la Gateway et dans les microservices, autorisation par rôle et par propriétaire, TLS/mTLS, isolation réseau, coffre de secrets, journalisation et audit, filtrage des données envoyées au LLM et outils MCP en lecture seule.

Le POC est mono-utilisateur, sans cloisonnement bancaire complet. Utiliser uniquement des données fictives. Les réponses du LLM ne doivent jamais autoriser ni exécuter des virements.

---

**ESSAYOUTI ATIQA — Master SDIA, ENSET Mohammedia**  
Université Hassan II de Casablanca — Année universitaire 2026/2027
