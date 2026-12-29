package ml.kalanblowso.academicstructure.api;

import java.util.UUID;

/**
 * Résout l'identifiant du compte courant depuis le contexte de sécurité Spring.
 *
 * <p>Factorise la logique d'extraction du sujet (principal JWT / session BFF) en un UUID de
 * compte, auparavant dupliquée dans chaque contrôleur et adaptateur REST. Le contrat suppose
 * que le principal porte soit un username parsable en UUID ({@link
 * org.springframework.security.core.userdetails.UserDetails#getUsername()}), soit une méthode
 * {@code getId()} retournant un UUID, soit une chaîne parsable en UUID.</p>
 */
public interface CurrentAccountIdResolver {

    UUID currentAccountId();
}
