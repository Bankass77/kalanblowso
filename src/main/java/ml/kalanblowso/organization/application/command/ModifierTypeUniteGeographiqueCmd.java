package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de modification d'un type d'unite geographique.
 */
public record ModifierTypeUniteGeographiqueCmd(
        Id id,
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
}
