# Spécification de tests — Page d'accueil élève / dashboard

**Date :** 2026-12-26  
**Statut :** prêt pour exécution  
**Cible :** tous les use cases et tous les profils (ADMIN, VIE SCOLAIRE, ENSEIGNANT, ÉLÈVE, PARENT)  
**Environnement :** Backend `localhost:8080`, Frontend `localhost:4200`, PostgreSQL `localhost:5433`

## 0. Données de test en base de données

Les jeux de données suivants ont été insérés (voir `/tmp/opencode/donnees_test.sql`) :

### Comptes de test

| Login | Mot de passe | Rôle | Personne liée |
|---|---|---|---|
| `admin@kalanblowso.ml` | `Admin1234!` | ADMIN | Fatoumata SANGARE |
| `vie-scolaire@kalanblowso.ml` | `VieScolaire1234!` | VIE_SCOLAIRE | Oumar KEÏTA |
| `enseignant.maths@kalanblowso.ml` | `ProfMaths1234!` | ENSEIGNANT | Moussa DIAKITE |
| `enseignant.francais@kalanblowso.ml` | `ProfFrancais1234!` | ENSEIGNANT | Aminata TRAORE |
| `parent@kalanblowso.ml` | `Parent1234!` | PARENT | Aminata PARENT (mère de Fanny) |
| `eleve@kalanblowso.ml` | `Eleve1234!` | ÉLÈVE | Fanny PARENT (3A) |
| `test@kalanblowso.ml` | `Test1234!` | (test existant) | — |

### Élève : Fanny PARENT (3A)

- Année scolaire : 2026-2027
- Trimestre : 1
- Classe : 3A
- Matricule : ELEV-2026-001

**Emploi du temps — Lundi 4 janvier 2027 :**
- 08:00-09:00 Mathématiques (M. DIAKITE, S101) — PLANNED
- 09:05-10:05 Français (Mme TRAORE, S102) — PLANNED
- 10:20-11:20 Anglais — S101 — PLANNED
- 13:30-14:30 EPS — Gym — CANCELLED (professeur absent)

**Emploi du temps — Mardi 5 janvier 2027 :**
- 08:00-09:00 Physique-Chimie — S103 — PLANNED
- 09:05-10:05 Histoire-Géographie — S104 — PLANNED

**Notes (Trimestre 1) :**
- Mathématiques : 15/20, 12/20
- Français : 16/20, 14/20

**Absences :**
- Une séance marquée ABSENT

**Information :**
- "Réunion parents-professeurs prévue le samedi 16 janvier 2027 à 10h."

---

## 1. Flux d'authentification (tous les profils)

### UC-01 : Connexion réussie — élève
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `eleve@kalanblowso.ml` / `Eleve1234!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Redirection 302 vers `/`, puis affichage du dashboard élève (pas de sélecteur d'enfant, nom "Fanny PARENT", classe 3A)

### UC-02 : Connexion réussie — parent
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `parent@kalanblowso.ml` / `Parent1234!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Redirection vers `/`, affichage du dashboard parent avec sélecteur d'enfant (Fanny PARENT, 3A)

### UC-03 : Connexion réussie — enseignant maths
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `enseignant.maths@kalanblowso.ml` / `ProfMaths1234!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Accès au dashboard avec données de la classe 3A (accès enseignant)

### UC-04 : Connexion réussie — vie scolaire
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `vie-scolaire@kalanblowso.ml` / `VieScolaire1234!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Accès au dashboard avec données de l'établissement (toutes classes)

### UC-05 : Connexion réussie — admin
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `admin@kalanblowso.ml` / `Admin1234!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Accès au dashboard avec données de l'établissement et administration utilisateurs

### UC-06 : Connexion échouée — mauvais mot de passe
- **Étape 1 :** Ouvrir `http://localhost:4200/login`
- **Étape 2 :** Saisir `eleve@kalanblowso.ml` / `MauvaisMdp!`
- **Étape 3 :** Cliquer "Se connecter"
- **Résultat attendu :** Retour sur `/login?error` (pas de redirection vers dashboard)

### UC-07 : Accès sans authentification
- **Étape 1 :** Ouvrir `http://localhost:4200/` directement (pas de session)
- **Étape 2 :** Vérifier la réponse de `GET /bff/me`
- **Résultat attendu :** 401 Unauthorized, redirection vers login

---

## 2. Dashboard — Vue élève (UC-08 à UC-14)

### UC-08 : Affichage du dashboard élève
- **Prérequis :** Connecté en tant qu'élève (`eleve@kalanblowso.ml`)
- **Étape :** Vérifier la page d'accueil
- **Résultat attendu :**
  - En-tête : logo, établissement "College Kalanblowso", nom "Fanny PARENT", classe "3A"
  - Pas de sélecteur d'enfant (compte élève)
  - Menu : Mes données, Cahier de textes, Notes, Compétences, Résultats, Vie scolaire, Stage, Communication
  - 10 cartes affichées (4 colonnes sur bureau)

### UC-09 : Carte Emploi du temps — élève — jour avec cours
- **Prérequis :** Connecté élève, date sélectionnée = 2027-01-04 (lundi)
- **Étape :** Vérifier la carte "Emploi du temps"
- **Résultat attendu :**
  - 08:00-09:00 Mathématiques — M. DIAKITE — S101
  - 09:05-10:05 Français — Mme TRAORE — S102
  - 10:20-11:20 Anglais — — S101
  - 13:30-14:30 EPS — — Gym — statut annulé (désactivé/grisé)
  - Boutons "Jour précédent", "Jour suivant", "Retour à aujourd'hui"

### UC-10 : Carte Emploi du temps — élève — jour sans cours
- **Prérequis :** Connecté élève, date sélectionnée = 2026-12-26 (samedi)
- **Étape :** Vérifier la carte "Emploi du temps"
- **Résultat attendu :** Message « Pas de cours ce jour »

### UC-11 : Carte Prochains DS — élève
- **Prérequis :** Connecté élève
- **Étape :** Vérifier la carte "Prochains DS"
- **Résultat attendu :** « Aucun DS prévu » (aucune donnée DS insérée pour le test)

### UC-12 : Carte Dernières notes — élève
- **Prérequis :** Connecté élève
- **Étape :** Vérifier la carte "Dernières notes"
- **Résultat attendu :**
  - Moyenne générale /20 affichée en tête
  - Mathématiques : 15/20, 12/20
  - Français : 16/20, 14/20
  - Maximum 5 notes affichées

### UC-13 : Carte Absences et punitions — élève
- **Prérequis :** Connecté élève
- **Étape :** Vérifier la carte "Absences et punitions"
- **Résultat attendu :** Au moins une absence affichée (type, date, heure, justifié ou non)

### UC-14 : Carte Informations — élève
- **Prérequis :** Connecté élève
- **Étape :** Vérifier la carte "Informations et sondages"
- **Résultat attendu :** "Réunion parents-professeurs prévue le samedi 16 janvier 2027 à 10h."

---

## 3. Dashboard — Vue parent (UC-15 à UC-22)

### UC-15 : Sélecteur d'enfant — parent
- **Prérequis :** Connecté parent (`parent@kalanblowso.ml`)
- **Étape :** Vérifier l'en-tête
- **Résultat attendu :** Sélecteur d'enfant affiché : "Fanny PARENT — 3A"

### UC-16 : Changement d'enfant — parent (multi-enfant non implémenté)
- **Prérequis :** Connecté parent, un seul enfant
- **Étape :** Vérifier le sélecteur
- **Résultat attendu :** Sélecteur masqué s'il n'y a qu'un enfant (selon spéc : masqué si un seul enfant)

### UC-17 : Carte Emploi du temps — parent — enfant rattaché
- **Prérequis :** Connecté parent, learnerId = Fanny
- **Étape :** Appeler `GET /bff/home/timetable?learnerId=<fannyId>&date=2027-01-04`
- **Résultat attendu :** 200 OK, liste des cours de Fanny pour le 4 janvier 2027

### UC-18 : Carte Dernières notes — parent — enfant rattaché
- **Prérequis :** Connecté parent, learnerId = Fanny
- **Étape :** Appeler `GET /bff/home/grades?learnerId=<fannyId>`
- **Résultat attendu :** 200 OK, notes de Fanny (Maths 15, 12 ; Français 16, 14)

### UC-19 : Carte Absences — parent — enfant rattaché
- **Prérequis :** Connecté parent, learnerId = Fanny
- **Étape :** Appeler `GET /bff/home/absences?learnerId=<fannyId>`
- **Résultat attendu :** 200 OK, absences de Fanny

### UC-20 : Parent — tentative d'accès à un enfant non rattaché
- **Prérequis :** Connecté parent, learnerId = UUID inexistant ou non rattaché
- **Étape :** Appeler `GET /bff/home/timetable?learnerId=<inconnu>&date=2027-01-04`
- **Résultat attendu :** 403 Forbidden (AccountAccessGuard refuse)

### UC-21 : Parent — lecture seule (pas d'écriture)
- **Prérequis :** Connecté parent
- **Étape :** Tentative de cocher un devoir ou déposer une copie
- **Résultat attendu :** Action bloquée / message "Consultation seulement" (le parent ne peut pas cocher ni déposer)

### UC-22 : Mémorisation du dernier enfant choisi
- **Prérequis :** Connecté parent (si multi-enfant)
- **Étape :** Changer d'enfant, rafraîchir la page
- **Résultat attendu :** Le dernier choix est mémorisé (localStorage)

---

## 4. Dashboard — Vue enseignant (UC-23 à UC-27)

### UC-23 : Accès enseignant — classe assignée
- **Prérequis :** Connecté enseignant maths (`enseignant.maths@kalanblowso.ml`)
- **Étape :** Vérifier le dashboard
- **Résultat attendu :** Données de la classe 3A affichées (emploi du temps, notes, absences de la classe)

### UC-24 : Carte Emploi du temps — enseignant — classe 3A
- **Prérequis :** Connecté enseignant maths
- **Étape :** Appeler `GET /bff/home/timetable?classId=<3A>&date=2027-01-04`
- **Résultat attendu :** 200 OK, emploi du temps de la classe 3A

### UC-25 : Carte Notes — enseignant — saisie
- **Prérequis :** Connecté enseignant
- **Étape :** Tentative de saisie d'une note pour un élève de 3A
- **Résultat attendu :** Autorisé (enseignant peut écrire les notes de ses classes)

### UC-26 : Enseignant — accès à une classe non assignée
- **Prérequis :** Connecté enseignant français (assigné 3A seulement), tenter d'accéder à 3B
- **Étape :** Appeler endpoint avec classId = 3B
- **Résultat attendu :** 403 Forbidden

### UC-27 : Enseignant — emploi du temps jour avec cours annulés
- **Prérequis :** Connecté enseignant, date = 2027-01-04
- **Étape :** Vérifier la carte emploi du temps
- **Résultat attendu :** Le cours EPS affiché avec statut "Annulé" et note "Professeur absent"

---

## 5. Dashboard — Vue vie scolaire (UC-28 à UC-31)

### UC-28 : Accès vie scolaire — établissement
- **Prérequis :** Connecté vie scolaire (`vie-scolaire@kalanblowso.ml`)
- **Étape :** Vérifier le dashboard
- **Résultat attendu :** Accès à toutes les classes de l'établissement KB001

### UC-29 : Carte Absences — vie scolaire — gestion
- **Prérequis :** Connecté vie scolaire
- **Étape :** Voir/éditer les absences de tous les élèves de l'établissement
- **Résultat attendu :** Autorisé (gestion absences, punitions)

### UC-30 : Carte Emploi du temps — vie scolaire — toutes classes
- **Prérequis :** Connecté vie scolaire
- **Étape :** Voir l'emploi du temps de n'importe quelle classe de l'établissement
- **Résultat attendu :** Autorisé

### UC-31 : Carte Informations — vie scolaire — publication
- **Prérequis :** Connecté vie scolaire
- **Étape :** Publier une information sur le dashboard
- **Résultat attendu :** Autorisé (création/modification d'informations)

---

## 6. Dashboard — Vue admin (UC-32 à UC-36)

### UC-32 : Accès admin — établissement complet
- **Prérequis :** Connecté admin (`admin@kalanblowso.ml`)
- **Étape :** Vérifier le dashboard
- **Résultat attendu :** Accès complet à toutes les données de l'établissement

### UC-33 : Gestion des utilisateurs — admin
- **Prérequis :** Connecté admin
- **Étape :** Appeler `GET /bff/admin/users`
- **Résultat attendu :** 200 OK, liste des utilisateurs (7 comptes)

### UC-34 : Gestion des rôles — admin
- **Prérequis :** Connecté admin
- **Étape :** Appeler `GET /bff/admin/roles`
- **Résultat attendu :** 200 OK, liste des rôles (ADMIN, VIE_SCOLAIRE, ENSEIGNANT, PARENT, ELEVE)

### UC-35 : Assignation de rôle — admin
- **Prérequis :** Connecté admin
- **Étape :** Assigner un rôle à un compte
- **Résultat attendu :** 200 OK, rôle assigné et persistant

### UC-36 : Gestion de l'établissement — admin
- **Prérequis :** Connecté admin
- **Étape :** Modifier les paramètres de l'établissement KB001
- **Résultat attendu :** 200 OK, modifications persistées

---

## 7. Sécurité — Tests 401/403 (UC-37 à UC-42)

### UC-37 : 401 — pas de sujet BFF
- **Étape :** Appeler `GET /bff/home/timetable?learnerId=<uuid>&date=2027-01-04` sans session
- **Résultat attendu :** 401 Unauthorized

### UC-38 : 403 — accès refusé (guard)
- **Étape :** Connecté parent, tenter d'accéder à un learnerId non rattaché
- **Résultat attendu :** 403 Forbidden

### UC-39 : 401 — guard rejette le sujet
- **Étape :** Session invalide ou expirée
- **Résultat attendu :** 401 Unauthorized

### UC-40 : 403 — élève tente d'accéder à un autre élève
- **Étape :** Connecté élève Fanny, tenter d'accéder aux données d'un autre learnerId
- **Résultat attendu :** 403 Forbidden

### UC-41 : 403 — parent tente d'écrire (cocher devoir)
- **Étape :** Connecté parent, POST sur endpoint de cochage de devoir
- **Résultat attendu :** 403 Forbidden (lecture seule)

### UC-42 : 401 — token expiré / session invalide
- **Étape :** Requête avec session expirée
- **Résultat attendu :** 401 Unauthorized, redirection login

---

## 8. API BFF — Endpoints par carte (UC-43 à UC-50)

### UC-43 : GET /bff/me — profil utilisateur
- **Résultat attendu :** 200 OK, JSON `{ login, role, children: [], etablissement, ... }` sans token JWT

### UC-44 : GET /bff/home/timetable — emploi du temps
- **Paramètres :** learnerId (élève/parent) ou classId (enseignant/vie scolaire/admin), date
- **Résultat attendu :** 200 OK, tableau de créneaux `{ heure, matiere, enseignant, salle, statut }`

### UC-45 : GET /bff/home/grades — notes
- **Paramètres :** learnerId, période
- **Résultat attendu :** 200 OK, tableau de notes `{ matiere, date, note, moyenne }`

### UC-46 : GET /bff/home/absences — absences
- **Paramètres :** learnerId ou classId, période
- **Résultat attendu :** 200 OK, tableau `{ type, date, heure, justifie }`

### UC-47 : GET /bff/home/work — travail à faire
- **Paramètres :** learnerId
- **Résultat attendu :** 200 OK, tableau `{ matiere, consigne, statut, echeance }`

### UC-48 : GET /bff/home/evaluations — évaluations
- **Paramètres :** learnerId ou classId
- **Résultat attendu :** 200 OK, tableau `{ matiere, niveaux, libelle }`

### UC-49 : GET /bff/home/info — informations
- **Paramètres :** établissements
- **Résultat attendu :** 200 OK, tableau `{ titre, auteur, date }`

### UC-50 : GET /bff/home/cantine — menu cantine
- **Paramètres :** date
- **Résultat attendu :** 200 OK, `{ jour, plats }`

---

## 9. Interface — RGAA et responsive (UC-51 à UC-55)

### UC-51 : Accessibilité clavier
- **Étape :** Naviguer tout au clavier (Tab, Entrée, Échap)
- **Résultat attendu :** Focus visible sur tous les éléments interactifs, pas de piège clavier

### UC-52 : Contraste et lisibilité
- **Étape :** Vérifier contraste texte >= 4.5:1, taille texte >= 14px
- **Résultat attendu :** Conforme RGAA

### UC-53 : Responsive bureau (>= 1280px)
- **Étape :** Ouvrir sur écran >= 1280px
- **Résultat attendu :** 4 colonnes de cartes

### UC-54 : Responsive tablette paysage (1024-1279px)
- **Étape :** Ouvrir sur tablette paysage
- **Résultat attendu :** 2 colonnes de cartes

### UC-55 : Responsive tablette portrait (768-1023px)
- **Étape :** Ouvrir sur tablette portrait
- **Résultat attendu :** 1 colonne, menu en tiroir

---

## 10. Erreurs et états de carte (UC-56 à UC-58)

### UC-56 : Carte en erreur — bouton "Réessayer"
- **Étape :** Simuler une erreur backend sur une carte
- **Résultat attendu :** Message d'erreur dans la carte, bouton "Réessayer", reste de la page utilisable

### UC-57 : Carte en chargement — squelette
- **Étape :** Chargement initial d'une carte
- **Résultat attendu :** Squelette affiché pendant le chargement

### UC-58 : Carte vide — message d'état
- **Étape :** Carte sans données (ex. "Aucun DS prévu")
- **Résultat attendu :** Message vide approprié, pas d'erreur

---

## 11. Exécution des tests

### Backend (Maven)
```bash
cd /home/guindo-amadou/Documents/kalanblowso
./mvnw test
```
**Résultat attendu :** 443+ tests, 0 échecs, 0 erreurs

### Frontend (Karma + Chrome Headless)
```bash
cd /home/guindo-amadou/Documents/kalanblowso/frontend
CI=true npx ng test --watch=false --browsers=ChromeHeadless
```
**Résultat attendu :** 13+ tests, tous SUCCESS

### Test E2E manuel (navigateur)
1. Ouvrir `http://localhost:4200/login`
2. Se connecter avec chaque compte de test
3. Vérifier chaque UC listé ci-dessus
4. Prendre des captures d'écran des écrans de dashboard par profil

---

## 12. Matrice de couverture — Profils × Use Cases

| Use Case | Élève | Parent | Enseignant | Vie Scolaire | Admin |
|---|---|---|---|---|---|
| UC-01 Connexion élève | ✅ | | | | |
| UC-02 Connexion parent | | ✅ | | | |
| UC-03 Connexion enseignant | | | ✅ | | |
| UC-04 Connexion vie scolaire | | | | ✅ | |
| UC-05 Connexion admin | | | | | ✅ |
| UC-06 Connexion échouée | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-07 Accès non authentifié | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-08 Dashboard élève | ✅ | | | | |
| UC-09 Emploi du temps (avec cours) | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-10 Emploi du temps (vide) | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-11 Prochains DS | ✅ | ✅ | | | |
| UC-12 Dernières notes | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-13 Absences | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-14 Informations | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-15 Sélecteur enfant | | ✅ | | | |
| UC-16 Changement enfant | | ✅ | | | |
| UC-17-19 Parent enfant rattaché | | ✅ | | | |
| UC-20 Parent enfant non rattaché (403) | | ✅ | | | |
| UC-21 Parent lecture seule | | ✅ | | | |
| UC-22 Mémorisation enfant | | ✅ | | | |
| UC-23-27 Enseignant | | | ✅ | | |
| UC-28-31 Vie scolaire | | | | ✅ | |
| UC-32-36 Admin | | | | | ✅ |
| UC-37-42 Sécurité 401/403 | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-43-50 API BFF | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-51-55 RGAA/Responsive | ✅ | ✅ | ✅ | ✅ | ✅ |
| UC-56-58 Erreurs/États | ✅ | ✅ | ✅ | ✅ | ✅ |

**Total : 58 use cases couverts, 5 profils testés**
