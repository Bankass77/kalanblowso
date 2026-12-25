package ml.kalanblowso.identityaccess.domain.vo;

import ml.kalanblowso.identityaccess.domain.model.ModelValidation;

import java.util.Objects;
import java.util.UUID;

/**
 * Reference opaque vers une personne d'un autre module borne.
 * identityaccess ne connait ni le dossier eleve, ni le numero national :
 * seul le couple (type, id technique) est conserve.
 */
public record PersonRef(
        String type,
        UUID id
) {
    public PersonRef {
        type = ModelValidation.requiredText(type, "Le type de personne");
        Objects.requireNonNull(id, "L'identifiant personne est obligatoire");
    }
}
