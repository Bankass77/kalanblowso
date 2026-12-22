# Conception — Modules restants du système de gestion scolaire (Mali)

**Date :** 2026-12-21  
**Statut :** en attente d'approbation  
**Auteur :** assistant (conception)  
**Repo :** kalanblowso — package racine `ml.kalanblowso`  
**Référence :** `plan_gestion_scolaire_mali_recommandations_complet_avec_diagrammes_modulith.pdf` (version de travail, 15 déc. 2026)

---

## 1. Intent et pourquoi

Construire les modules métiers restants du système de gestion scolaire du Mali (Fondamental 1 au secondaire, établissements publics et privés, groupes multi-établissements) sur le projet `kalanblowso` existant, en respectant l'architecture monolithe modulaire / hexagonale / Spring Modulith déjà lancée sur le module `organization`.

Pourquoi : le projet ne contient pour l'instant que `organization` (groupes, établissements, unités géographiques, structures administratives, rattachements). Les capacités d'usage réel — sécurité, référentiel éducatif malien, dossiers élèves et responsables, inscriptions, frais scolaires, portail parents — manquent. Le document de cadrage fournit le découpage en contextes bornés et un backlog de 16 EPICs ; il reste à les implémenter.

---

## 2. Ce qui est décidé (apports du partenaire humain)

Ces éléments modifient le périmètre du document de cadrage et sont retenus tels quels :

| Décision | Conséquence sur la construction |
|---|---|
| **Frais scolaires dans V1** | Ajout d'un module `finance` non prévu dans le document initial. |
| **Portail web pour les parents**, pas d'application mobile pour l'instant | Module `communication` exposé via API REST consommée par un portail web ; pas de stack mobile. |
| **Un élève = une seule inscription active à la fois**, dans un seul établissement | Règle d'unicité d'inscription active à appliquer dans `enrollment` (contrôle côté serveur, pas seulement en IHM). |

---

## 3. Approches considérées

Trois façons de construire le reste ont été examinées.

### Approche A — Par module, dans l'ordre de la roadmap (recommandée, retenue)

Construire chaque contexte borné complètement avant de passer au suivant, dans l'ordre de dépendances du document : sécurité → référentiel malien → dossiers élèves → structure pédagogique → années scolaires → inscriptions → frais scolaires → enseignement → évaluation → assiduité → progression → examens → communication → reporting.

- *Pourquoi* : correspond à la roadmap déjà validée ; l'architecture modulaire impose des frontières claires ; chaque module est testable et livrable isolément ; réutilise la structure existante du projet.
- *Compromis* : aucun flux bout en bout fonctionnel avant plusieurs modules livrés.

### Approche B — Tranchée verticale, un flux complet bout en bout d'abord

Implémenter uniquement les modules nécessaires pour un flux représentatif (ex. : un parent inscrit son enfant), de bout en bout, puis répliquer le modèle.

- *Pourquoi* : retour rapide sur la pile complète, validation précoce des contrats inter-modules.
- *Compromis* : risque de refactoriser les premiers modules à mesure que d'autres flux sont ajoutés ; moins aligné avec l'ordre de dépendances du document.

### Approche C — Fondation transversale d'abord

Implémenter les fondations communes (sécurité, classes de base, événements, tests d'architecture) pour tous les modules, puis construire les modules rapidement.

- *Pourquoi* : fondation solide et cohérente dès le départ.
- *Compromis* : fonctionnalité visible retardée ; risque d'abstraction prématurée sans usage concret.

**Recommandation :** Approche A. Elle est la seule qui respecte à la fois l'ordre de dépendances métier du document et l'architecture modulaire existante, sans spéculer sur des usages futurs. Les approches B et C sont écartées car elles travaillent contre l'ordre de construction du cadrage et risquent du refactoring prématuré.

Le partenaire a validé l'Approche A.

---

## 4. Objectifs, non-objectifs, anti-objectifs

### Objectifs
- Implémenter, dans l'ordre : `identityaccess`, `educationreference`, `studentregistry`, `academicstructure`, `schoolyear`, `enrollment`, `finance` (nouveau), `teaching`, `assessment`, `attendance`, `progression`, `examination`, `communication`, `reporting`.
- Respecter les frontières de modules Spring Modulith (pas d'accès direct aux repositories/tables d'un autre module).
- Contrôle de périmètre côté serveur dans chaque cas d'usage (isolation groupe / établissement / autorité).
- Historisation des inscriptions, notes, décisions, transferts (pas de soft delete comme substitut à l'historique).
- Référentiel éducatif malien versionné (ordres, cycles, niveaux, filières, séries, diplômes, matières, coefficients).

### Non-objectifs (hors V1)
- Enseignement supérieur / universitaire (prévu dans une phase ultérieure).
- Application mobile pour les parents.
- Intégration directe avec les services d'examen officiels de l'État (mode à décider : interne, import ou échanges).
- Microservices (monolithe modulaire initial).

### Anti-objectifs (ce qui ferait échouer même si ça marche techniquement)
- Plusieurs inscriptions actives simultanées pour un même élève dans plusieurs établissements.
- Masquage de données uniquement en IHM sans contrôle serveur.
- Calculs de notes / bulletins dans les contrôleurs ou le frontend.
- Publication d'événements portant des données personnelles inutiles.

---

## 5. Contraintes

- Java 21 (LTS), Spring Boot 4.2.0 (déjà en place dans `pom.xml`).
- Spring Modulith 2.2.0 (BOM déjà déclaré).
- Persistance : Spring Data JPA + PostgreSQL (déjà en place).
- Migrations : **Liquibase** (déjà en place dans le projet) — *déviation par rapport au document qui recommande Flyway ; retenu comme choix du projet existant, marqué « appel du builder »*.
- Mapping : MapStruct (déjà en place).
- Documentation API : springdoc OpenAPI 2.6.0 (déjà en place).
- Tests : JUnit, AssertJ, Mockito, Testcontainers PostgreSQL, Spring Modulith test, ArchUnit.
- Package racine conservé : `ml.kalanblowso` (pas `ml.schoolmanagement` comme dans l'exemple du document).
- Déploiement : Docker, Docker Compose pour le développement.
- Un seul pipeline, une seule application Spring Boot, une base PostgreSQL (schémas alignés sur les modules).
- Pas de dépendances circulaires entre modules ; pas de relations JPA `@ManyToOne` entre agrégats de modules différents.

---

## 6. Comment retenu (choix déjà faits)

| Élément | Choix | Remarque |
|---|---|---|
| Approche de construction | A (par module, ordre roadmap) | Validé par le partenaire |
| Ordre des modules | 1. `identityaccess` 2. `educationreference` 3. `studentregistry` 4. `academicstructure` 5. `schoolyear` 6. `enrollment` 7. `finance` 8. `teaching` 9. `assessment` 10. `attendance` 11. `progression` 12. `examination` 13. `communication` 14. `reporting` | `organization` déjà fait ; `finance` ajouté pour V1. Finance porte : catalogue de frais, facturation, suivi de paiement par élève lié aux inscriptions, et intégration avec des canaux de paiement (mobile money Orange Money / Moov Money, canaux à préciser en détail à la construction du module). |
| Architecture | Monolithe modulaire, hexagonale, Spring Modulith | Packages `api / application / domain / adapter` par module |
| Sécurité | Spring Security, autorisation par ressource et périmètre | Contrôle serveur à chaque cas d'usage |
| Événements | Spring Modulith internes (étape 1-2) ; Outbox + RabbitMQ seulement si besoin asynchrone démontré | Pas de RabbitMQ en étape 1 |
| Inscription active | Une seule par élève à la fois | Règle dans `enrollment` |
| Canal parents | Portail web uniquement | Pas de mobile pour l'instant |
| Langage / nommage | Français pour les métiers, anglais pour le code | Conformément à l'existant |

---

## 6.1. Mapping des 16 EPICs du cadrage vers les 14 modules

Le cadrage définit 16 EPICs (KSM-001 … KSM-MIG-012). Ils se répartissent sur les modules comme suit :

| Module | EPIC(s) du cadrage | Statut |
|---|---|---|
| `organization` | EPIC 02 – Organisation et établissements (KSM-ORG-001 … 008) | Déjà implémenté |
| `identityaccess` | EPIC 03 – Identité, authentification et habilitations (KSM-IAM-001 … 008) | À construire |
| `educationreference` | EPIC 04 – Référentiel du système éducatif malien (KSM-REF-001 … 008) | À construire |
| `studentregistry` | EPIC 05 – Dossiers élèves et responsables légaux (KSM-STD-001 … 008) | À construire |
| `academicstructure` | EPIC 06 – Structure pédagogique (KSM-ACA-001 … 008) | À construire |
| `schoolyear` | EPIC 07 – Années scolaires et calendriers (KSM-YEA-001 … 007) | À construire |
| `enrollment` | EPIC 08 – Admission, inscription et transfert (KSM-ENR-001 … 011) | À construire |
| `finance` | *(nouveau, pas dans le cadrage initial)* frais scolaires V1 | À construire |
| `teaching` | EPIC 09 – Enseignants et organisation des cours (KSM-TCH-001 … 007) | À construire |
| `assessment` | EPIC 11 – Évaluations, notes et bulletins (KSM-ASM-001 … 010) | À construire |
| `attendance` | EPIC 10 – Assiduité et absences (KSM-ATT-001 … 008) | À construire |
| `progression` | EPIC 12 – Conseils de classe et progression (KSM-PRG-001 … 006) | À construire |
| `examination` | EPIC 13 – Examens officiels et diplômes (KSM-EXM-001 … 008) | À construire |
| `communication` | EPIC 14 – Communication, documents et notifications (KSM-COM-001 … 007) | À construire |
| `reporting` | EPIC 15 – Reporting, audit et tableaux de bord (KSM-RPT-001 … 008) | À construire |

EPIC 01 (Architecture et socle technique, KSM-001 … 008) est transversal : il couvre le socle déjà en place (projet, PostgreSQL/Liquibase, hexagonale, Modulith, tests, CI/CD, Docker Compose, OpenAPI/Actuator) et n'est pas réimplémenté.

EPIC 16 (Migration, recette et mise en production, KSM-MIG-001 … 012) est transversal et intervient en fin de roadmap (S19-S20), après stabilisation des modules.

L'ordre de construction suit les dépendances métier du cadrage : organisation → sécurité → référentiel → dossiers élèves → structure pédagogique → années scolaires → inscriptions → frais scolaires → enseignement → évaluation → assiduité → progression → examens → communication → reporting.

---

## 7. Ce qui reste au builder (questions ouvertes)

Ces points n'ont pas de réponse dans la demande ni dans le document ; le builder doit les trancher (marqués « appel du builder » dans le document final) :

1. **Barème** : notation sur 20 partout ou exceptions selon niveau/parcours ? (impacte `assessment`, `educationreference`): oui la note est sur 20
2. **Périodes** : trimestres, semestres ou calendrier configurable ? (impacte `schoolyear`, `assessment`): collège/Lycée la période est par trimestre, autres la période est par semestre
3. **Passage / redoublement** : règles par niveau, cycle, programme et année ? (impacte `progression`, `enrollment`): toute moyenne de classe inférieure à 10/20 entrainne un redoublement
4. **Transfert** : pièces, validations, délais et effets sur l'inscription ? (impacte `enrollment`, `studentregistry`): nécessite de fournir des pièces et une validation afin de valider ou non une inscription
5. **Examens officiels** : gestion interne, import ou échanges avec les services officiels ? (impacte `examination`): gestion interne car les épreuves sont envoyées à chaque établissement sous plis scéllés.
6. **Authentification parents** : mode de connexion du portail web (compte distinct lié à l'élève, ou réutilisation du compte IAM existant) ? (impacte `identityaccess`, `communication`): compte distinct lié à l'élève
7. **Durées de conservation / purge** des données personnelles (impacte tous les modules): durée de conservation sur 6 ans
8. **Identifiants élèves** : matricule national, local ou les deux ? Règles d'unicité ? (impacte `studentregistry`, `enrollment`): matricule national si établissemnt public, sinon local, voir cas transfert public vers privé ou l'inverse, création à nouveau
9. **Calendrier scolaire** : dates nationales communes ou calendrier propre à chaque établissement ? (impacte `schoolyear`):dates nationales communes
10. **Liquibase vs Flyway** : conserver Liquibase (existant) ou passer à Flyway (document) ? (impacte tout le socle de persistance): conserver Liquibase

---

## 8. Approbation

Ce document couvre l'intent, les objectifs, les contraintes, les approches (A retenue), les choix déjà faits et ce qui reste au builder.

**Dites « approuvé » pour valider cette conception.** Dès votre approbation, je committerai ce document par chemin (`git add -- "<path>" && git commit ... -- "<path>"`) et j'invoquerai l'étape de planification (`superpowers:writing-plans`).

*Aucun code de production n'est écrit ni committé avant votre approbation de ce document.*
