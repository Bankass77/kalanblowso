package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Règle configurable de compatibilité entre un type parent et un type enfant.
 * Les règles de niveaux intermédiaires obligatoires restent portées par la configuration
 * métier et ne sont pas déduites par cette classe.
 */
public record CompatibiliteTypeGeographique(
        Id id,
        Id typeParentId,
        Id typeEnfantId,
        StatutReference statut
) {
    public CompatibiliteTypeGeographique {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(typeParentId, "Le type parent");
        ModelValidation.requiredId(typeEnfantId, "Le type enfant");
        if (typeParentId.equals(typeEnfantId)) {
            throw new IllegalArgumentException("Un type géographique ne peut pas être son propre parent");
        }
        if (statut == null) throw new NullPointerException("Le statut est obligatoire");
    }
}
