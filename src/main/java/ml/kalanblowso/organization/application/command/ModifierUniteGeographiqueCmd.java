package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de modification d'une unite geographique.
 */
public record ModifierUniteGeographiqueCmd(
        Id id,
        String code,
        String nom,
        Id typeUniteGeographiqueId,
        StatutUniteGeographique statut,
        UUID actorId,
        String reason,
        String operation
) {
}
