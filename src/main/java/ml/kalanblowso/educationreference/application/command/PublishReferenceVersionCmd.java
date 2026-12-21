package ml.kalanblowso.educationreference.application.command;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

import java.util.UUID;

/**
 * Commande de publication d'une version de referentiel.
 */
public record PublishReferenceVersionCmd(
        ReferenceId id,
        String version,
        UUID actorId,
        String reason,
        String operation
) {
}
