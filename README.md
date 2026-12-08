# Calma WorkSpace

Application web de réservation de salles pour un centre de travail et de révision collectifs.
Projet Scrum du cours Méthodes agiles (D-IINFO, ISIMS Sfax).

- Back-end : Java 17, Spring Boot 3, Spring Security (JWT), PostgreSQL (dossier `backend`)
- Front-end : Angular 18 (dossier `frontend`)

## Lancer le projet
Prérequis : JDK 17, Maven, Node.js 18+, PostgreSQL.

1. Créer la base : `CREATE DATABASE calma;` (utilisateur et mot de passe : variables `DB_USER` et `DB_PASSWORD`, `postgres` par défaut) // psql -U postgres -h localhost -p 5432 -d postgres
2. Back-end : `cd backend && mvn spring-boot:run` (http://localhost:8080) // .\mvnw.cmd spring-boot:run
3. Front-end : `cd frontend && npm install && npm start` (http://localhost:4200, les appels `/api` sont redirigés vers le back-end)
4. Tests : `cd backend && mvn test`

Compte gérant de test : `gerant@calma.tn` / `Gerant123!` (développement uniquement). Les types de salle, leurs tarifs et quatre salles sont créés au premier démarrage.

## Conventions Git
- `main` : versions livrées à la fin de chaque sprint (tags `sprint-1`, ...)
- `develop` : intégration
- `feature/USx-y-nom` : une branche par user story, créée depuis `develop`
- Commits : message court en français qui commence par la user story, par exemple « US4.1 : ajout du formulaire de réservation »

# Calma WorkSpace

Application web de **réservation de salles** pour un centre de travail et de révision collectifs.
Projet Scrum du cours de Méthodes Agiles (2ème année ING INFO, ISIMS, Université de Sfax), réalisé sous la direction de Dr. Moez Ali.

> Un client cherche une salle libre, la réserve et paie à l'heure ou à la journée. Le gérant configure les salles, les tarifs et les règles, et les agents accueillent les clients et enregistrent les paiements.

---

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Technologies](#technologies)
- [Architecture](#architecture)
- [Structure du dépôt](#structure-du-dépôt)
- [Installation et lancement](#installation-et-lancement)
- [Tests](#tests)
- [Organisation Scrum](#organisation-scrum)
- [Workflow Git](#workflow-git)
- [Équipe](#équipe)

---

## Fonctionnalités

Quatre types d'utilisateurs, chacun avec son propre espace :

| Rôle | Ce qu'il peut faire |
|---|---|
| **Client** | S'inscrire et se connecter, chercher une salle libre (date, heure, nombre de personnes), réserver seul ou en groupe, voir le prix avant de confirmer |
| **Gérant** | Ajouter, modifier ou supprimer des salles, fixer les tarifs (heure et jour), définir la durée maximale d'une réservation et le délai entre deux réservations, créer les comptes des agents |
| **Agent de suivi** | Consulter le planning du jour pour préparer l'accueil des clients |
| **Agent de paiement** | Enregistrer le paiement d'une réservation et remettre le reçu |

Règles importantes :

- Une salle ne peut jamais être réservée deux fois sur le même créneau, même si deux clients la demandent en même temps.
- Une réservation n'a qu'un seul paiement, et chaque paiement donne un reçu avec un numéro unique.
- Les mots de passe ne sont jamais enregistrés en clair, et chaque page est protégée selon le rôle.

## Technologies

| Partie | Technologie |
|---|---|
| Back-end | Java 17, Spring Boot 3, API REST |
| Sécurité | Spring Security, authentification par JWT, mots de passe hachés (BCrypt) |
| Base de données | PostgreSQL |
| Front-end | Angular 18 |
| Tests | JUnit, Mockito |
| Outils | Git et GitHub, GitHub Actions, Jira, Confluence, PlantUML, Figma |

## Architecture

L'application est découpée en quatre couches. Chaque couche ne parle qu'à celle qui est juste en dessous, et les règles de gestion sont dans la couche service.

```
Interface web (Angular)
        │
Contrôleurs (API REST)
        │
Services (règles de gestion)
        │
Accès aux données (repositories) ──► PostgreSQL
```

Le modèle métier comprend les classes `Utilisateur` (et `Client`), `Salle`, `TypeSalle`, `Reservation`, `ReglesReservation`, `Paiement` et `Recu`. Les diagrammes de classes et de séquence sont dans le dossier `docs/`.

## Structure du dépôt

```
calma-workspace/
├── backend/    API Spring Boot (modele, service, repository, controller)
├── frontend/   Application Angular
├── docs/       Diagrammes (PlantUML), maquettes et documentation
└── README.md
```

## Installation et lancement

Prérequis : JDK 17, Maven, Node.js 18+, PostgreSQL.

1. Créer la base : `CREATE DATABASE calma;` (utilisateur et mot de passe : variables `DB_USER` et `DB_PASSWORD`, `postgres` par défaut) // psql -U postgres -h localhost -p 5432 -d postgres
2. Back-end : `cd backend && .\mvnw.cmd spring-boot:run` (http://localhost:8080) // 
3. Front-end : `cd frontend && npm install && npm start` (http://localhost:4200, les appels `/api` sont redirigés vers le back-end)
4. Tests : `cd backend && mvn test`

Compte gérant de test : `gerant@calma.tn` / `Gerant123!` (développement uniquement). Les types de salle, leurs tarifs et quatre salles sont créés au premier démarrage.


## Tests

Les règles de gestion (authentification, salles, réservations, réservations de groupe) sont testées avec JUnit et Mockito. Depuis le dossier `backend` :

```bash
./mvnw test                    # Windows : .\mvnw test
```

Une user story n'est considérée comme terminée que si ses tests passent et que le build automatique (GitHub Actions) est vert.

## Organisation Scrum

Le projet a été mené avec Scrum : un Sprint 0 de préparation, puis trois sprints d'environ une semaine. Le Product Backlog contient **13 user stories pour 67 story points**.

| Sprint | Thème | User stories | Points |
|---|---|---|---|
| Sprint 0 | Préparation (équipe, outils, conception) | – | – |
| Sprint 1 | Comptes, salles et disponibilités | US1.1, US1.2, US1.3, US2.1, US3.1 | 26 |
| Sprint 2 | Réservations et règles | US4.1, US4.2, US4.3, US4.4 | 23 |
| Sprint 3 | Prix, paiement et planning | US5.1, US5.2, US5.3, US6.1 | 18 |

Le suivi se fait dans Jira (backlog, tableau des tâches, burndown charts). Le rapport complet du projet décrit le déroulement de chaque sprint.

## Workflow Git

| Élément | Convention |
|---|---|
| `main` | Versions livrées à la fin de chaque sprint |
| `develop` | Branche d'intégration |
| `feature/USx-y-nom` | Une branche par user story |
| Commits | Message court en français qui commence par la user story. |
| Pull request | Relue par une autre personne que l'auteur avant la fusion |

## Équipe

| Nom | Rôle Scrum |
|---|---|
| Asma Abdellaoui | Product Owner (et développement) |
| Ibtihel Yengui | Scrum Master (et développement) |
| Mariem Bouden | Développement |

Enseignant responsable : **Dr. Moez Ali**.

---

Projet réalisé dans un cadre pédagogique, année universitaire 2026/2027.