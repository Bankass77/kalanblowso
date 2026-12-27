# Épics & priorités — kalanblowso

## Contexte (vérifié)
- Dépôt : `kalanblowso` (confirmé). Backend Spring Boot hexagonal, Angular/PrimeNG côté front (PrimeNG à confirmer dans le code front), PostgreSQL.
- Déjà en place : login BFF/OIDC+TOTP réutilisé, guards rôle front/back, BFF apprenant avec 401/403, pages profil/menu/cartes, absences élèves/enseignants (CRUD minimal), ProblemDetail.
- Écarts : périmètre fin (enseignant/classes/participants), compteurs effectifs RGPD, inscriptions administration seule, dépôt copies, accessibilité RGAA, tests Testcontainers/ArchUnit de preuve.

## Hypothèses (à valider)
- H1 : on reste sur le monolithe modulaire hexagonal (pas de microservices) tant qu’aucune contrainte de déploiement indépendante n’est prouvée.
- H2 : « année scolaire » existe déjà comme concept ; toute donnée métier nouvelle y sera rattachée.
- H3 : les compteurs F/G sont des agrégats anonymisés (aucune liste nominative par sexe).

## Épics (priorité logique)

### E1 — Sécurité & périmètre (P0)
**But :** chaque profil ne voit/modifie que son périmètre, côté serveur.
- US1.1 (tous) : accès refusé par défaut ; 401 sans session, 403 hors périmètre. *Vérifié partiellement.*
- US1.2 (enseignant) : limiter notes/absences/devoirs/appel à ses classes/ses élèves (lien compte→enseignant→classe).
- US1.3 (enseignant) : absences enseignants « les miennes » sans `teacherId` arbitraire.
- US1.4 (tous) : discussions/notifications limitées aux participants/propriétaire. *Partiel.*
- US1.5 (admin) : gestion absences enseignants (validation, motif visible admin/enseignant concerné). *Partiel.*
**AC clés :** Given enseignant A When GET absences classe B Then 403 ; Given élève When GET notification d’autrui Then 403.  
**Tâches :** port d’autorisation périmètre (application), requêtes de propriété, guards contrôleurs/BFF, tests intégration.

### E2 — Inscriptions & effectifs RGPD (P0)
**But :** inscriptions par administration seule ; compteurs fiables par année scolaire.
- US2.1 (admin) : créer/valider un dossier d’inscription et affecter un élève à une classe.
- US2.2 (admin) : voir compteurs en direct par classe/niveau/établissement, rattachés à l’année scolaire.
- US2.3 (admin) : voir répartition filles/garçons/non renseigné en agrégat uniquement.
- US2.4 (admin) : voir dossiers en attente séparément des inscrits validés.
- US2.5 (système) : refuser une affectation au-delà de la capacité (atomique/verrou ou `@Version`).
**AC clés :** Given classe capacité 30 et 30 validés When affecter 31e Then 409/ProblemDetail ; Given inscription non validée When compteur Then non comptée ; Given requête compteur When exécutée Then COUNT/GROUP BY (pas de chargement entités) ; sexe absent des listes nominatives.  
**Tâches :** modèle inscription/année/capacité, requêtes lecture dédiées, endpoint lecture, UI admin, Testcontainers comptage, ArchUnit.

### E3 — Auth & politiques de compte (P1)
**But :** règles de connexion validées.
- US3.1 : mot de passe provisoire élève + changement 1ère connexion.
- US3.2 : blocage après N échecs + message unique.
- US3.3 : TOTP obligatoire enseignants/admins.
- US3.4 : connexion e-mail ou matricule (type INE), unicité inter-établissements. *UI partielle.*
**AC/Tests :** un test par règle ; pas de fuite d’existence de compte.

### E4 — Parcours élève/parent/enseignant (P1)
**But :** vues utiles avec données réelles.
- US4.1 (élève) : jour par défaut ; période trimestre/semestre à la demande (EDT + devoirs).
- US4.2 (élève/parent) : notes/20, moyenne période avec coefficients établissement ; parent consultation seule + choix enfant.
- US4.3 (enseignant) : appel/devoirs/notes/copies sur ses classes.
- US4.4 (élève) : dépôt copie PDF/Word/Excel/JPG/PNG, 20 Mo max.

### E5 — Accessibilité RGAA 4 (P1, transverse)
**But :** parcours utilisable clavier/lecteur d’écran.
- US5.1 : labels/erreurs/formats, `aria-describedby`/`aria-live`, focus erreur.
- US5.2 : emploi du temps alternative clavier/liste/tableau ; conflits en texte.
- US5.3 : contrastes, zoom 200%, reflow 320px.
- US5.4 : déclaration d’accessibilité + lien pied de page (si organisme public). *À valider.*
**DoD accessibilité :** test clavier + NVDA/VoiceOver par composant PrimeNG modifié.

### E6 — Qualité & preuves (P1, transverse)
- ArchUnit (domain sans dépendance, adapters->ports).
- Testcontainers pour requêtes comptage/affectation atomique.
- Un test par règle de gestion ; CI verte avant “terminé”.

## Ordre de traitement (logique)
1. **E1 périmètre enseignant/notifications** (sécurité, risque RGPD) — petit, testable.
2. **E2 inscriptions + compteurs** (fondation métier, année scolaire, atomique) — cœur admin.
3. **E3 politiques auth** (règles déjà validées).
4. **E4 vues réelles + dépôt copie**.
5. **E5/E6** en continu sur chaque ticket.

## Première tranche proposée (à implémenter maintenant)
**E1-US1.3/1.4 + début E2-US2.1/2.2 (lecture compteurs)**
- Corriger absence enseignant “mine” : endpoint basé sur identité authentifiée (pas de `teacherId` client arbitraire) ; admin garde la vue globale.
- Ajouter requête lecture compteurs inscriptions validées par classe (`COUNT/GROUP BY`, filtrée année scolaire), endpoint admin, test.
- Valeur par défaut : année scolaire = paramètre requis ; sexe agrégé = `F/M/NON_RENSEIGNE` ; capacité non bloquante tant que champ capacité absent (**à valider**).
