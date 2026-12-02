# Calma WorkSpace : API du backend et tests

## 1. Fonctionnement général

- **Authentification** : jeton JWT, à envoyer dans l'en-tête `Authorization: Bearer <jeton>`.
- **Renouvellement** : chaque requête authentifiée renvoie un nouveau jeton dans l'en-tête `X-New-Token`. La session expire donc après 15 minutes d'inactivité (`calma.jwt.minutes`).
- **Rôles** : `CLIENT`, `GERANT`, `AGENT_SUIVI`, `AGENT_PAIEMENT`.
- **Erreurs** : réponse JSON `{ "message": "..." }`. Code 400 pour une validation ou une règle métier, 401 pour une authentification refusée, 403 pour un rôle insuffisant, 404 pour une ressource introuvable.
- **Mots de passe** : hachés avec BCrypt, 8 caractères minimum.
- **Compte de développement** : `gerant@calma.tn` (rôle `GERANT`), créé au démarrage par `DonneesInitiales`.

## 2. Endpoints

### Authentification (`/api/auth`)

| Méthode | URL | Accès | Rôle |
|---|---|---|---|
| POST | `/api/auth/inscription` | Public | Crée un compte client. Corps : `nom`, `email`, `motDePasse`, `profil` (`ETUDIANT`, `ELEVE_SECONDAIRE`, `DEVELOPPEUR`, `ENTREPRENEUR`). Réponse 201. L'email est refusé s'il est déjà utilisé. |
| POST | `/api/auth/connexion` | Public | Corps : `email`, `motDePasse`. Réponse : `token`, `role`, `nom`. Même message d'erreur (401) pour un email inconnu et pour un mauvais mot de passe. |
| PUT | `/api/auth/profil` | Connecté | Modifie le profil de l'utilisateur connecté. Corps : `profil`. |

### Agents (`/api/agents`)

| Méthode | URL | Accès | Rôle |
|---|---|---|---|
| POST | `/api/agents` | `GERANT` | Crée un compte agent. Corps : `nom`, `email`, `motDePasse`, `role` (`AGENT_SUIVI` ou `AGENT_PAIEMENT` uniquement). Réponse 201. |

### Salles (`/api/salles`)

| Méthode | URL | Accès | Rôle |
|---|---|---|---|
| GET | `/api/salles` | Connecté | Liste des salles, triées par nom. |
| GET | `/api/salles/types` | Connecté | Liste des types de salle. |
| POST | `/api/salles` | `GERANT` | Ajoute une salle. Corps : `nom`, `capacite` (> 0), `typeId`, `equipements`. Le nom doit être unique. Réponse 201. |
| PUT | `/api/salles/{id}` | `GERANT` | Modifie une salle (mêmes règles). |
| DELETE | `/api/salles/{id}` | `GERANT` | Supprime une salle. Refusé si elle a une réservation confirmée à venir. Réponse 204. |

### Disponibilités (`/api/disponibilites`)

| Méthode | URL | Accès | Rôle |
|---|---|---|---|
| GET | `/api/disponibilites?jour=2026-12-10&debut=09:00&fin=11:00&nb=4` | `CLIENT` | Salles libres sur tout le créneau et assez grandes pour `nb` personnes. Le créneau doit être cohérent (début avant fin), dans les heures d'ouverture (8h à 20h) et ne pas être passé. |

### Réservations (`/api/reservations`)

| Méthode | URL | Accès | Rôle |
|---|---|---|---|
| POST | `/api/reservations` | `CLIENT` | Réserve une salle. Corps : `salleId`, `jour`, `debut`, `fin`, `type` (`REVISION_PERSONNELLE`, `TACHE_PERSONNELLE`, `REUNION`, `FORMATION_GROUPE`), `nbParticipants`. Pour une réservation de groupe (réunion, formation), `nbParticipants` est obligatoire (au moins 2) et ne doit pas dépasser la capacité. Réponse 201, statut `CONFIRMEE`. |
| GET | `/api/reservations/mes` | `CLIENT` | Réservations du client connecté, de la plus récente à la plus ancienne. |

### Règles métier appliquées à une réservation

1. Le créneau est cohérent, dans les heures d'ouverture, et pas dans le passé.
2. La salle existe.
3. Le nombre de participants ne dépasse pas la capacité de la salle.
4. Aucune autre réservation confirmée ne chevauche le créneau dans cette salle.

## 3. Pas encore implémenté

- Annulation et modification d'une réservation (le statut `ANNULEE` existe mais aucun endpoint ne l'utilise).
- Calcul du prix et paiement (`Reservation.prix` reste vide, prévu au Sprint 3, US5.2).
- Heures d'ouverture configurables (US4.4).
- Fonctionnalités des agents de suivi et de paiement (seule la création de leur compte existe).

## 4. Tests

Lancer les tests : `.\mvnw.cmd test`. Résultat actuel : **8 classes, 26 tests, 0 échec.** Ce sont des tests unitaires de la couche service (pas de test des contrôleurs ni d'intégration avec la base).

| Classe | Tests | Ce qui est vérifié |
|---|---|---|
| `InscriptionTest` | 2 | Création d'un compte client avec mot de passe haché ; refus d'un email déjà utilisé. |
| `ConnexionTest` | 3 | Connexion avec les bons identifiants ; refus d'un mauvais mot de passe ; même message pour un email inconnu et un mauvais mot de passe. |
| `JwtServiceTest` | 2 | Le jeton contient l'email et le rôle ; un jeton modifié est refusé. |
| `CreationAgentTest` | 3 | Refus d'un rôle qui n'est pas agent ; création d'un agent de paiement sans profil ; refus d'un email déjà utilisé. |
| `SalleServiceTest` | 5 | Ajout d'une salle valide ; refus d'un nom déjà utilisé ; refus d'une capacité nulle ; refus de la suppression avec une réservation à venir ; suppression possible sans réservation à venir. |
| `DisponibiliteServiceTest` | 5 | Refus d'une date passée, d'un horaire hors ouverture et d'une fin avant le début ; seules les salles libres et assez grandes sont proposées ; liste vide si tout est occupé. |
| `ReservationServiceTest` | 3 | Réservation solo ; refus d'un créneau déjà pris ; refus d'une salle inconnue. |
| `ReservationGroupeTest` | 3 | Réunion acceptée dans la capacité avec le nombre de participants conservé ; refus d'une salle trop petite ; refus d'une réunion sans nombre de participants. |
