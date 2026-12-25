package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Version d'un referentiel educatif. Immuable après publication.
 */
public record ReferenceVersion(
        ReferenceId id,
        String version,
        boolean publiee,
        java.time.Instant datePublication
) {
    public ReferenceVersion {
        ModelValidation.requiredId(id, "L'identifiant");
        version = ModelValidation.requiredText(version, "La version");
    }
}
