package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de creation d'un statut juridique.
 */
public record CreerStatutJuridiqueCmd(
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
}
