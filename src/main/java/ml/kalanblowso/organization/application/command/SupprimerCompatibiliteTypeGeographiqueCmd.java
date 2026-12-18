package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de suppression d'une compatibilite type geographique.
 */
public record SupprimerCompatibiliteTypeGeographiqueCmd(
        Id id,
        UUID actorId,
        String reason,
        String operation
) {
}
