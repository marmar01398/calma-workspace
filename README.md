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

## Avancement
| Sprint | User stories | État |
| --- | --- | --- |
| 1 | US1.1 inscription, US1.2 connexion, US1.3 comptes agents, US2.1 gestion des salles, US3.1 recherche | Terminé |
| 2 | US4.1 réservation seul, US4.2 réservation de groupe, US4.3 anti-chevauchement, US4.4 règles du gérant | En cours |
| 3 | US5.1, US5.2, US5.3, US6.1 | À faire |

## Conventions Git
- `main` : versions livrées à la fin de chaque sprint (tags `sprint-1`, ...)
- `develop` : intégration
- `feature/USx-y-nom` : une branche par user story, créée depuis `develop`
- Commits : message court en français qui commence par la user story, par exemple « US4.1 : ajout du formulaire de réservation »
