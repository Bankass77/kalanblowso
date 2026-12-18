package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de creation d'un type d'unite geographique.
 */
public record CreerTypeUniteGeographiqueCmd(
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
}
