package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;

import java.util.Locale;
import java.util.Objects;

/**
 * Compte d'acces (identite technique). Un compte n'est pas un eleve :
 * il peut exister sans PersonRef, et un eleve sans compte.
 * Le login est l'email unique normalise (IA-08) ou, a defaut d'email,
 * un username genere par l'administration (IA-08b).
 */
public record Account(
        AccountId id,
        String login,
        AccountStatus status,
        PersonRef personRef
) {
    public Account {
        ModelValidation.requiredId(id, "L'identifiant");
        login = ModelValidation.requiredText(login, "Le login").toLowerCase(Locale.ROOT);
        Objects.requireNonNull(status, "Le statut est obligatoire");
    }

    public Account withPersonRef(PersonRef newPersonRef) {
        return new Account(id, login, status, newPersonRef);
    }

    public Account withStatus(AccountStatus newStatus) {
        return new Account(id, login, newStatus, personRef);
    }
}
