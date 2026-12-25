# SmartFile EMI – application (MVP, US-01 à US-12)

Application web Spring Boot (Java 17) / PostgreSQL / Thymeleaf qui répartit les arrivées au restaurant de l'EMI par réservation d'un créneau de 15 min et contrôle QR à l'entrée. Code dérivé des documents SFE-CDC-001 v1.1, SFE-AGL-001, rapport UML et maquettes Figma.

## 1. Prérequis (une seule fois)
| Outil | Version | Vérifier |
|---|---|---|
| JDK | 17 ou plus | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Docker Desktop | récent | `docker -v` |
| VS Code + extensions | « Extension Pack for Java », « Spring Boot Extension Pack » (proposées par `.vscode/extensions.json`) | |

## 2. Lancer en local
```bash
cd smartfile-emi
docker compose up -d db          # PostgreSQL 16 sur localhost:5432 (base/utilisateur/mot de passe : smartfile)
mvn spring-boot:run              # ou : VS Code > Spring Boot Dashboard > smartfile-emi > Run
```
Ouvrir http://localhost:8080. Flyway crée les tables (`V1__init.sql`) au premier démarrage.

Comptes de démonstration (créés si `DEV_DATA=true`, mot de passe `lsimis2028`) :
`admin@emi.ac.ma` (→ /admin), `agent@emi.ac.ma` (→ /scanner), `etudiant1@student.emi.ac.ma` … `etudiant5@student.emi.ac.ma`.
Une inscription réelle envoie un lien de confirmation : sans SMTP configuré, **le lien s'affiche dans la console**.

Tests : `mvn test` (règles du CDC §4.3, heure limite, bornes des paramètres, jeton – sans base de données).

Scénario de démonstration : étudiant1 réserve un créneau → /ticket affiche le QR → se connecter en agent sur un 2e navigateur → /scanner (HTTPS requis pour la caméra hors localhost ; sinon onglet « Matricule » : `M1001`) → l'écran vert/rouge s'affiche. Le contrôle ne passe que le jour même et dans la fenêtre du créneau ±5 min : pour tester, mettez temporairement l'ouverture/durée de façon à englober l'heure actuelle (Paramètres), et réservez sur le créneau du jour généré au démarrage via la base (`creneaux` du jour) ou attendez la veille.

## 3. Où est chaque exigence
| Sprint / US | Code |
|---|---|
| S1 US-01 EF-01 | `AuthService`, `AuthController`, `TentativesListener`, `SecurityConfig` (BCrypt, domaine, verrou 5 échecs/10 min) |
| S1 US-02 EF-02 | `SecurityConfig` (RBAC serveur), `AdminController /comptes` |
| S1 US-03 EF-16 | `CreneauService.genererPour`, `ParametresValidateur`, `AdminController /parametres` |
| S2 US-04 EF-04 | `creneaux.html` + `/api/creneaux` (sondage 5 s) |
| S2 US-05 EF-05/06 | `ReservationService.reserver` (`SELECT … FOR UPDATE`, verrou d'unicité, CHECK en base) |
| S2 US-06 EF-07 | `HeureLimite`, `CreneauService.limiteDepassee` (horloge serveur, Africa/Casablanca) |
| S3 US-07 EF-08/09 | `ReservationService.changer / annuler` |
| S3 US-08 EF-10 | `QrService`, `ticket.html`, `sw.js` (cache hors ligne) |
| S3 US-09 EF-11/12/13 | `ValidationAcces` (fonction pure), `ControleService`, `scanner.html/js` |
| S4 US-10 EF-14 | `ControleService.parMatricule` |
| S4 US-11 EF-17 | `StatsService`, `admin/dashboard.html` (rafraîchi toutes les 30 s) |
| S4 US-12 EF-03/18 | reset mot de passe (`AuthService`), `/admin/export.csv`, `PurgeService` (90 jours) |

## 4. Processus et pratiques à suivre (ce que le CDC impose à la MOE)
1. **Git** : `git init`, branche `main` toujours déployable ; une branche par exigence `feature/US-05-EF-05` ; fusion uniquement par Pull Request relue par le binôme ; commits préfixés `EF-05 : vérification de la capacité en transaction`.
2. **Jira (clé SEC)** : une story = un ticket ; nommer la branche avec la clé Jira pour le lien automatique ; colonnes À faire → En cours → En revue → Terminé ; mettre à jour le statut chaque jour (Daily 9h00).
3. **Definition of Ready** avant de coder : story au gabarit « En tant que… », exigence EF-xx, points, critères Gherkin, sous-tâches SMART, maquette validée.
4. **Definition of Done** : code fusionné via PR relue, tests verts en CI (`.github/workflows/ci.yml`, GitHub Actions), critères vérifiés par l'autre membre, déployé en HTTPS, démo en Sprint Review, accepté par le PO.
5. **Tests** : toute règle métier = classe sans Spring (`regles/`) + test JUnit ; couverture visée ≥ 60 % (ajouter JaCoCo) ; tests de sécurité MockMvc par rôle ; tests d'intégration des transactions sur un PostgreSQL de test (Testcontainers).
6. **Sécurité/configuration** : aucun secret dans le dépôt (variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, `REMEMBER_KEY`, `BASE_URL`, `DEV_DATA=false` en production, `spring.mail.*`).
7. **Déploiement** : `docker build -t smartfile .` puis hébergeur gratuit avec PostgreSQL managé et HTTPS (obligatoire pour la caméra, CT-04) ; supervision gratuite sur `/actuator/health` toutes les 5 min (ENF-08).
8. **Journal des décisions** : noter les choix d'architecture dans un `DECISIONS.md` (le CDC l'exige).

## 5. Écarts assumés et reste à faire
- **Temps réel** : sondage JSON toutes les 5 s (repli explicitement autorisé par EF-04). Pour le SSE, ajouter un `SseEmitter` diffusé après `reserver/changer/annuler`.
- **Relance sur contention** (3 tentatives, EF-06) : non implémentée ; le verrou pessimiste sérialise déjà les écritures par créneau.
- **Clé d'idempotence réseau** (UML 2.4.5) et statut « En revue » : non codés.
- **Domaine institutionnel** : `student.emi.ac.ma` est un **placeholder** à fixer par la MOA (Paramètres).
- **Hors code** : relevé terrain (annexe A), tests de charge 300 requêtes (US-13), pilote + SUS + simulation (US-14), PV de recette, démarches CNDP.
- Je n'ai pas pu compiler ni exécuter ce projet dans mon environnement (Maven Central non accessible) : le premier `mvn test` peut révéler de petites corrections.
