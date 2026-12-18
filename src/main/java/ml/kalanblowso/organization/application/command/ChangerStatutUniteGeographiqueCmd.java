package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de changement de statut d'une unite geographique.
 */
public record ChangerStatutUniteGeographiqueCmd(
        Id id,
        StatutUniteGeographique statut
) {
}
