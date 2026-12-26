# Page d'accueil élève — Design spec

**Date :** 2026-12-25  
**Statut :** approuvé pour planification (avant implémentation frontend)  
**Stack :** Angular + PrimeNG (front), Spring Boot + PostgreSQL (back, modulith hexagonal)

## 1. Objectif

En moins de 10 secondes, l'élève ou son parent sait quoi faire aujourd'hui, ce qui arrive bientôt et ce qui a changé.

**Utilisateurs :** l'élève (ex. Fanny PARENT, 3A) et ses parents, sur tablette et ordinateur de bureau.  
**Règle :** la page n'est pas personnalisable : mêmes cartes et même ordre pour tous.

## 2. Structure de page

| Zone | Contenu | Question |
|---|---|---|
| En-tête | Logo, établissement, nom, classe, avatar, actions, sélecteur de vue | Suis-je sur le bon compte ? |
| Menu | Mes données, Cahier de textes, Notes, Compétences, Résultats, Vie scolaire, Stage, Communication | Où aller ? |
| Colonne 1 | Emploi du temps du jour | Où dois-je être ? |
| Colonne 2 | Prochains DS, Travail à faire | Que dois-je préparer ? |
| Colonne 3 | Absences et punitions, Dernières notes, Dernières évaluations | Où j'en suis ? |
| Colonne 4 | Agenda, Informations et sondages, Discussions, Menu de la cantine | Que se passe-t-il ? |

### Vue parent
- Même page, sélecteur d'enfant dans l'en-tête (nom + classe), masqué s'il n'y a qu'un enfant.
- Changer d'enfant recharge toutes les cartes ; le dernier choix est mémorisé.
- Le parent consulte seulement : il ne coche pas les devoirs et ne dépose pas de copie.

### Vue élève
- Sélecteur d'enfant masqué (pas de multi-enfant pour un compte élève).
- Le'élève peut cocher un devoir comme fait/non fait et déposer une copie.

### Vue admin / vie scolaire / enseignant
- Accès aux mêmes données mais avec scope établissement/classe (pas de sélecteur d'enfant).
- Administration des absences, emplois du temps, informations.

## 3. Spécifications des blocs

Chaque bloc = carte (titre, contenu court, lien vers page détaillée).

| Bloc | Affiche | Actions | Si vide |
|---|---|---|---|
| Emploi du temps | Jour, semaine (Q1/Q2), cours : heure, matière, enseignant, salle | Jour précédent/suivant, retour à aujourd'hui | « Pas de cours ce jour » |
| Prochains DS | Date, matière, intitulé, horaire, salle ; 3 maximum | Ouvrir le détail | « Aucun DS prévu » |
| Travail à faire | Groupé par échéance : matière, consigne (2 lignes), statut | Cocher fait/non fait, déposer copie si demandé | « Rien à faire, profite » |
| Absences et punitions | Type, date, heure, justifié ou non | Ouvrir le détail | « Rien à signaler » |
| Dernières notes | Moyenne générale /20 de la période en cours en tête, puis matière, date, note /20 ; 5 max | Ouvrir le détail | « Pas encore de note » |
| Dernières évaluations | Matière, niveaux de compétences acquis | Voir le libellé de chaque niveau | « Pas encore d'évaluation » |
| Agenda | Date, titre ; 3 événements puis « +N » | Voir tout | « Aucun événement » |
| Informations et sondages | Titre, auteur | Lire, répondre au sondage | « Aucune information » |
| Discussions | Messages non lus | Ouvrir la messagerie | « Aucun nouveau message » |
| Menu de la cantine | Jour, plats | Changer de jour | « Menu non publié » |

## 4. Dépôt de copie

- Formats : PDF, Word (.doc, .docx), Excel (.xls, .xlsx), images (.jpg, .jpeg, .png).
- Poids max : 20 Mo par fichier. Nombre : 5 fichiers max par copie.
- Photos : compressées automatiquement avant l'envoi, en restant lisibles.
- Refus : message clair sous le bouton, avec les formats acceptés et la limite.
- Serveur : type réel vérifié, macros refusées, contrôle antivirus.

## 5. Vue Jour / Période

Sélecteur en haut : **Jour** (défaut) et **Trimestre** ou **Semestre** (selon découpage établissement). Disponible élève et parent. La page s'ouvre toujours sur Jour.

| Carte | Vue Jour | Vue Trimestre ou Semestre |
|---|---|---|
| Emploi du temps | Cours du jour | Semaine par semaine sur toute la période |
| Travail à faire et DS | À venir | Tous ceux de la période, groupés par semaine, filtre fait/non fait |
| Notes et moyenne | Dernières notes, moyenne période en cours | Toutes les notes et moyenne de la période choisie |
| Évaluations | Dernières évaluations | Toutes celles de la période |
| Absences et punitions | Derniers événements | Tous ceux de la période, avec total |
| Autres cartes | Contenu du jour et à venir | Masquées |

En vue période, on peut choisir une période passée ; celle en cours est présélectionnée.

## 6. Règles communes

- **Chargement :** chaque carte charge seule, avec un squelette.
- **Erreur :** message dans la carte et bouton « Réessayer » ; le reste de la page reste utilisable.
- **Nouveautés :** pastille « Nouveau » sur ce qui a changé depuis la dernière connexion.
- **Lisibilité :** texte >= 14 px, contraste 4,5:1.
- **Couleurs :** jamais seules ; niveaux de compétences et matières ont aussi un libellé.
- **Accessibilité (RGAA) :** tout au clavier, focus visible, titres structurés, boutons-icônes nommés.
- **Tactile :** zones cliquables >= 44 px.

| Écran | Disposition |
|---|---|
| Bureau >= 1280 px | 4 colonnes |
| Tablette paysage 1024–1279 px | 2 colonnes |
| Tablette portrait 768–1023 px | 1 colonne, menu en tiroir |

Téléphone non visé.

## 7. Décisions de conception (validées en planification)

- **Front** : app Angular/PrimeNG proposée dans `frontend/` (mono-repo), proxy `/bff` et `/api` vers le back.
- **Auth / identité** : endpoint BFF session `GET /bff/me` (pas sur la chaîne JWT stateless `/api/**`) car la page est pilotée par session BFF (D-S3). Le endpoint renvoie profil applicatif sans token.
- **Lien parent↔enfants** : `guardian` porte `person_ref_type/person_ref_id` (aligné sur `PersonRef` identityaccess) ; requête “learners par guardian personRef”. La persistance guardian/liaison learner_guardian doit être réconciliée (table `guardian` existe mais le mapping actuel est incomplet).
- **Règle métier** : un apprenant est inscrit/enrôlé dans **une et une seule classe** (enrollment/class assignment actif).
- **Timetable** : le modèle existant est un placeholder ; enrichissement par **nouveau** changeset Liquibase (pas de modification des changesets appliqués). `classId` normalisé en **UUID**. La table `timetable` est vide en environnement réel (confirmé) → migration `modifyDataType` sûre.
- **API dashboard** : 1 endpoint par carte, BFF/session, garde d’autorisation `AccountAccessGuard` (élève = soi uniquement ; parent = enfants rattachés uniquement ; parent = lecture seule).

## 8. Hors périmètre (V1 de cette page)

- Téléphone.
- Personnalisation de la page.
- Notifications temps réel / push.
- Édition de données métier depuis cette page (consultation + actions élève limitées : cocher devoir, déposer copie).

## 9. Profils et autorisations (AccountAccessGuard)

| Profil | Accès dashboard | Sélecteur enfant | Lecture | Écriture | Endpoints BFF autorisés |
|---|---|---|---|---|---|
| **Élève** | Oui (soi uniquement) | Non | Ses données (emploi du temps, notes, absences, etc.) | Cocher devoir, déposer copie | `/bff/me`, `/bff/home/timetable`, `/bff/home/grades`, `/bff/home/absences`, `/bff/home/work` |
| **Parent** | Oui (enfants rattachés uniquement) | Oui (nom + classe) | Données des enfants rattachés | Lecture seule | `/bff/me`, `/bff/home/timetable?learnerId=`, `/bff/home/grades?learnerId=`, `/bff/home/absences?learnerId=` |
| **Enseignant** | Oui (classe assignée) | Non | Données de sa/ ses classe(s) | Saisie notes, absences | `/bff/home/timetable?classId=`, `/bff/home/grades?classId=` |
| **Vie scolaire** | Oui (établissement) | Non | Toutes classes, tous élèves | Gestion absences, punitions | `/bff/home/absences?classId=`, `/bff/home/students?classId=` |
| **Admin** | Oui (établissement) | Non | Toutes classes, tous utilisateurs | Gestion utilisateurs, rôles, établissement | `/bff/admin/users`, `/bff/admin/roles`, `/bff/admin/etablissement` |

**Règles d'autorisation :**
- Élève : `assertCanReadLearner(accountId, learnerId)` où learnerId = propre compte
- Parent : `assertCanReadLearner(accountId, learnerId)` où learnerId est enfant rattaché via learner_guardian
- Enseignant : `assertCanReadClass(accountId, classId)` où classId est une classe assignée
- Vie scolaire / Admin : `assertCanReadEstablishment(accountId, etablissementId)`
- Écriture élève : `assertCanWriteLearnerAsStudent(accountId, learnerId)` uniquement pour soi-même

## 10. Décisions de conception (validées en planification)

- **Front** : app Angular/PrimeNG proposée dans `frontend/` (mono-repo), proxy `/bff` et `/api` vers le back.
- **Auth / identité** : endpoint BFF session `GET /bff/me` (pas sur la chaîne JWT stateless `/api/**`) car la page est pilotée par session BFF (D-S3). Le endpoint renvoie profil applicatif sans token.
- **Lien parent↔enfants** : `guardian` porte `person_ref_type/person_ref_id` (aligné sur `PersonRef` identityaccess) ; requête “learners par guardian personRef”. La persistance guardian/liaison learner_guardian doit être réconciliée (table `guardian` existe mais le mapping actuel est incomplet).
- **Règle métier** : un apprenant est inscrit/enrôlé dans **une et une seule classe** (enrollment/class assignment actif).
- **Timetable** : le modèle existant est un placeholder ; enrichissement par **nouveau** changeset Liquibase (pas de modification des changesets appliqués). `classId` normalisé en **UUID**. La table `timetable` est vide en environnement réel (confirmé) → migration `modifyDataType` sûre.
- **API dashboard** : 1 endpoint par carte, BFF/session, garde d’autorisation `AccountAccessGuard` (élève = soi uniquement ; parent = enfants rattachés uniquement ; parent = lecture seule).

## 8. Hors périmètre (V1 de cette page)

- Téléphone.
- Personnalisation de la page.
- Notifications temps réel / push.
- Édition de données métier depuis cette page (consultation + actions élève limitées : cocher devoir, déposer copie).
