# kalanblowso

Application Spring Boot (Java 21) - gestion scolaire, architecture modulaire (Modulith), avec PostgreSQL et Liquibase.

## Prérequis

- Java 21
- Maven wrapper (`./mvnw`) ou Maven 3.9+
- Docker (pour PostgreSQL via Docker Compose)

## Variables d'environnement

### Requises pour démarrer l'application complète

| Variable | Description |
|---|---|
| `DB_PASSWORD` | Mot de passe du user `kalanblowso_app` sur la base `kalanblowso_db` (PostgreSQL). |
| `TOTP_ENCRYPTION_KEY` | Clé AES-256 (base64) des secrets TOTP ; doit décoder en exactement 32 octets. Sans elle, le démarrage du contexte échoue (`Cle de chiffrement TOTP absente`). |

Générer une clé TOTP valide (32 octets encodés en base64) :

```bash
export TOTP_ENCRYPTION_KEY="$(python3 -c 'import base64,os;print(base64.b64encode(os.urandom(32)).decode())')"
```

⚠️ Une chaîne de 32 caractères seule ne suffit pas : le code exige du base64.

### Optionnelles (valeurs par défaut)

- `SIGNING_KEY_PKCS8` : clé RSA PKCS8 en base64 (si absente, paire éphémère générée au démarrage ; les tokens émis sont invalides au redémarrage).
- `SIGNING_KEY_ID` (défaut `kalanblowso-1`), `SIGNING_PREVIOUS_PUBLIC_KEYS`
- `ISSUER_URI` (défaut `http://localhost:8080`)
- `BFF_BASE_URL` (défaut `http://localhost:8080`), `BFF_CLIENT_ID` (défaut `kalanblowso-bff`), `BFF_CLIENT_SECRET`, `BFF_REDIRECT_URIS`, `BFF_POST_LOGOUT_REDIRECT_URIS`

## Démarrage

1. Démarrer PostgreSQL (Docker Compose).
2. Exporter `DB_PASSWORD` et `TOTP_ENCRYPTION_KEY`.
3. `./mvnw spring-boot:run`

## Tests

```bash
./mvnw test
```

Les tests utilisent H2 en mémoire et désactivent Liquibase.

## Changelogs

Le changelog racine (`src/main/resources/db/changelog/db.changelog-master.yaml`) assemble 15 maîtres par module (`src/main/resources/db/changelog/modules/<module>/db.changelog-<module>.yaml`). Les changelogs historiques sont dans `src/main/resources/db/changelog/init/`.
