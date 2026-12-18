package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de creation d'une unite geographique.
 */
public record CreerUniteGeographiqueCmd(
        String code,
        String nom,
        Id typeUniteGeographiqueId,
        StatutUniteGeographique statut
) {
}
