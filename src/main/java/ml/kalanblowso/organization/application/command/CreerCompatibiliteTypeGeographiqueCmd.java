package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de creation d'une regle de compatibilite entre types geographiques.
 */
public record CreerCompatibiliteTypeGeographiqueCmd(
        Id typeParentId,
        Id typeEnfantId,
        StatutReference statut
) {
}
