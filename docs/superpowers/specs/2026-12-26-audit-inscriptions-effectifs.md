# Audit — Inscriptions, effectifs, classes, groupes, EDT, accessibilité

Date: 2026-12-26. Dépôt: `kalanblowso` (code lu).

## 1. Inventaire (vérifié)

### Modules
- `enrollment` : inscription (agrégat `Enrollment` ACTIVE/CLOSED/TRANSFERRED + PENDING ajouté), affectation classe (`ClassAssignment`), ports/use cases inscription/validation/transfert/requête, repos JPA.
- `academicstructure` : `SchoolClass` (etablissementId, codeClasse, niveauOrdre, actif, anneeScolaire string), `Classroom` (capacite), `Subject`, etc. Pas de groupe pédagogique.
- `schoolyear` : `SchoolYear` agrégat (etablissementId, libellé, dates, actif, cloturee, périodes sans chevauchement) + `SchoolPeriod`.
- `studentregistry` : apprenant (`Learner`/entités) — pas de champ sexe lu dans le domaine.
- `teaching` : `Timetable`, `TeachingSession`, `TeacherAssignment` ; génération/conflits partiels à confirmer.
- `identityaccess` : comptes/rôles/OAuth2+BFF+TOTP, guards rôle.
- `attendance` : absences élèves/enseignants (sécurisé par compte pour “mine” enseignant).

### API/écrans existants (vérifiés cette session)
- API : `/api/enrollments/stats` + `/stats/pending` (admin/vie scolaire), `/api/enrollments` (POST dossier PENDING, admin), `/api/enrollments/{id}/validate` (admin), absences/teacher-absences/users/classes BFF.
- Front : page admin Inscriptions branchée sur stats/création/validation ; autres sections en démo contrôlée.

### Migrations
- Liquibase modulaire (`db/changelog/modules/*`). Ajouts cette session : `004-absence-declaration`, `005-teacher-absence`, `006-teacher-absence-account`.

### Tests (exécutés)
- Sécurité/périmètre : contrôleurs/BFF (16 tests ciblés précédents) + `CommunicationControllerTest` 403.
- E2 : `EnrollmentTest` (transition PENDING->ACTIVE), `EnrollmentControllerSecurityTest`, `EnrollmentStatsControllerSecurityTest`, `EnrollmentQueryInputPortTest` (COUNT/GROUP BY délégué) — 8 tests OK.

## 2. Écarts fonctionnels (vérifiés)

- **Groupes pédagogiques** : aucun modèle/port/API. (à créer)
- **Capacité classe / affectation atomique** : `SchoolClass` sans capacité ; `Classroom` a capacité mais n’est pas la classe pédagogique. Affectation classe (`ClassAssignment`) sans contrôle de capacité ni verrou. 
- **Inscriptions** : création dossier/validation existent ; manque liste/filtre/recherche/export, affectation classe, réinscription/transfert UI, statut annulé explicite.
- **Effectifs** : compteurs par classe/année (ACTIVE vs PENDING) OK ; manque F/G/non renseigné (pas de champ sexe), niveau/établissement/groupe scolaire, taux remplissage, comparaison années.
- **Sexe** : absent du domaine apprenant (RGPD : agrégat only, jamais nominatif) — **à arbitrer**.
- **Emploi du temps** : modèle `Timetable` existe ; import CSV/XLSX, validation étapes, génération assistée, conflits expliqués non vérifiés/absents.
- **Accessibilité** : pas d’audit RGAA ; formulaires démo améliorés (labels/placeholders/validation) mais pas conformes RGAA complets.

## 3. Règles métier à garder (existantes)
- Unicité inscription ACTIVE par apprenant+année (`Enrollment.verifierPasDeDoublon`).
- Année scolaire clôturée bloque validation (ajouté).
- `SchoolYear` : dates cohérentes, périodes non chevauchantes, clôture/réouverture.
- Sécurité serveur par rôle (`@PreAuthorize`) ; BFF apprenant 401/403.

## 4. À arbitrer ultérieurement

| ID | Sujet | Question | Options | Impact |
|---|---|---|---|---|
| A1 | Sexe apprenant | Stocker un attribut sexe pour agrégats ? | A) champ nullable + valeur NON_RENSEIGNE, agrégat only B) ne pas stocker | RGPD, compteurs F/G |
| A2 | Capacité | Capacité portée par `SchoolClass` ou `Classroom` ? | A) `capacity` nullable sur `SchoolClass` (défaut) B) lien classe->salle | affectation atomique |
| A3 | Statut inscription | Ajouter `CANCELLED` ? | A) ajouter statut B) garder CLOSED | workflow admin |
| A4 | Année scolaire classe | `SchoolClass.anneeScolaire` string vs `schoolYearId` UUID | A) migrer vers UUID B) garder string | cohérence modèle |
| A5 | Groupes pédagogiques | Élève multi-groupes ? | A) oui par matière/activité B) un seul groupe | modèle/contraintes EDT |
| A6 | EDT import | Formats/colonnes officiels ? | CSV/XLSX modèles à valider | import |

## 5. Prochaine implémentation (proposée)
1. A2 (défaut) : ajouter `capacity` nullable sur `SchoolClass` + migration + contrôle atomique à l’affectation (`@Version` ou verrou ligne) + test.
2. Affectation classe (admin) : endpoint `POST /api/enrollments/{id}/assign-class` avec capacité/vérif année.
3. Compteurs niveau/établissement (requêtes COUNT/GROUP BY dédiées).
4. Groupe pédagogique (nouvel agrégat) après arbitrage A5.
