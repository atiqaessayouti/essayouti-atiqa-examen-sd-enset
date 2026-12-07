# POC bancaire — Examen systèmes distribués ENSET

Six modules Maven : `beneficiaire-service`, `virement-service`, `chat-bot-service`, `gateway-service`, `discovery-service`, `config-service`. Frontend React indépendant. Java 21, Spring Boot 3.4.5, Spring Cloud 2024.0.2, Axon 4.11.3, Spring AI 1.0.0, H2 et Axon Server.

## Exécution (Windows / PowerShell)

Prérequis : Docker Desktop démarré, Git, Java 21 et Maven 3.9+ pour les tests hors Docker. Python 3 pour les tests REST. La clé OpenAI est facultative pour démarrer le POC, obligatoire pour les réponses du chatbot. Ne pas utiliser de vraies données bancaires.

```powershell
Copy-Item .env.example .env
notepad .env
# Remplir OPENAI_API_KEY si disponible.
docker compose up -d --build --wait --wait-timeout 360
docker compose ps
```

- Interface : http://localhost:3000
- Gateway : http://localhost:8080
- Eureka : http://localhost:8761
- Axon Server : http://localhost:8024
- Configuration : http://localhost:8888/beneficiaire-service/default

Les services métier et le chatbot sont internes au réseau Docker. Les ports exposés sont liés à localhost. Pour arrêter : `docker compose down` (conserve les volumes). `docker compose down -v` efface l'ensemble des événements et projections de démonstration.

## Tests

```powershell
mvn clean verify
python scripts/smoke.py
# Chatbot, uniquement si la clé est configurée :
$env:TEST_CHAT='1'
python scripts/smoke.py
```

Les tests unitaires Axon utilisent AggregateTestFixture. Le script REST vérifie les créations, modifications, refus métier, transitions et projections. Il attend la convergence des lectures (CQRS). Le fichier `docs/tests-regles.txt` contient une exécution réelle de tests Java purs ; les tests Maven/Docker/REST/MCP n'ont pas été exécutés dans l'environnement de génération. Le workflow GitHub Actions est fourni mais non déclenché.

Exemple de données fictives : RIB `123456789012345678901234`, montant `200`, type `NORMAL`. Le solde simulé est fixé à 10 000 DH pour chaque demande ; aucun débit réel ni réservation de solde. Un virement naît en PENDING et ne peut passer que vers EXECUTED, REJECTED, CANCELED (terminaux). La vérification du bénéficiaire à la création utilise une query Axon distante ; elle dépend de la cohérence éventuelle du modèle de lecture. Le type instantané est un attribut, pas un mécanisme de paiement réel. La suppression d'un bénéficiaire conserve l'historique des virements et des événements.

## API (via Gateway)

| Méthode | Route | Corps |
|---|---|---|
| POST | /api/beneficiaires | nom, prenom, rib, type (PHYSIQUE/MORALE) |
| GET | /api/beneficiaires | — |
| GET | /api/beneficiaires/{id} | — |
| PUT | /api/beneficiaires/{id} | même corps que POST |
| DELETE | /api/beneficiaires/{id} | — |
| POST | /api/virements | beneficiaireId, ribCompteDebite, montant, description, type (NORMAL/INSTANTANE) |
| GET | /api/virements | — |
| GET | /api/virements/{id} | — |
| PATCH | /api/virements/{id}/etat | etat |
| POST | /api/chat | message |

Les écritures renvoient 202 + identifiant ; le modèle de lecture est actualisé de manière asynchrone. Les refus métier renvoient une erreur 400. La date du virement est définie côté serveur. Les outils MCP Spring AI exposent uniquement les queries de lecture via SSE (`/sse`, `/mcp/message`). Le chatbot utilise un client MCP connecté aux deux services et transmet les outils au LLM. Pour preuve MCP, consulter les logs du chatbot et les réponses obtenues avec une clé valide ; vérifier que la réponse correspond aux données effectivement présentes.

## Git et consignes d'examen

Créer un dépôt privé sur GitHub, nom `nom-prenom-examen-sd-enset` (remplacer par ton identité). Exemple : `essayouti-atiqa-examen-sd-enset`.

```powershell
git init -b main
git add pom.xml .gitignore
git commit -m "Initialisation Maven multi-modules"
git remote add origin https://github.com/VOTRE-COMPTE/essayouti-atiqa-examen-sd-enset.git
git push -u origin main
```

Effectuer ensuite les commits réels espacés de 15 minutes en fonction de l'avancement (architecture, bénéficiaires, virements, MCP, services techniques, frontend, CI et rapport). Ne pas antidater les commits. Remplir le Google Sheet fourni, puis rendre le dépôt public à la fin de l'épreuve et soumettre le code et le rapport PDF dans Classroom. Ces actions restent à réaliser sur les comptes de l'étudiant.

## Sécurité — proposition uniquement (question 9)

OAuth2/OIDC avec fournisseur d'identité, JWT courts vérifiés à la Gateway **et** dans chaque microservice. Contrôle d'accès par rôles et par propriétaire du bénéficiaire/compte/virement ; les transitions d'exécution/rejet sont réservées aux opérations autorisées. TLS externe et mTLS interne, isolation réseau et contrôle des accès à Axon Server/H2/Config/Eureka/MCP. Secrets dans un coffre et hors Git ; données personnelles masquées, journalisation et audit avec correlation ID. Outils MCP en lecture seule, autorisation propagée par utilisateur, protection contre injection de prompt, filtrage des informations avant appel au LLM. La sécurité complète et le cloisonnement multi-client ne sont pas implémentés : POC mono-utilisateur fictif, non destiné à la production.
