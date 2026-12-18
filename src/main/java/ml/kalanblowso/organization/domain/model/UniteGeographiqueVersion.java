package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.Objects;

/**
 * Version bitemporelle dédiée à l'agrégat UniteGeographique.
 * snapshot contient l'état complet de l'agrégat pour cette version.
 */
public record UniteGeographiqueVersion(
        Id id,
        Id aggregateId,
        UniteGeographique snapshot,
        MetadonneesVersion metadonnees
) {
    public UniteGeographiqueVersion {
        ModelValidation.requiredId(id, "L'identifiant de version");
        ModelValidation.requiredId(aggregateId, "L'identifiant de l'agrégat");
        Objects.requireNonNull(snapshot, "Le snapshot complet est obligatoire");
        if (!aggregateId.equals(snapshot.id())) {
            throw new IllegalArgumentException("L'identifiant du snapshot doit correspondre à celui de l'agrégat");
        }
        Objects.requireNonNull(metadonnees, "Les métadonnées de version sont obligatoires");
    }
}
