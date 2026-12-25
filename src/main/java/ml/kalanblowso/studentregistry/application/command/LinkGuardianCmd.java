package ml.kalanblowso.studentregistry.application.command;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.UUID;

/**
 * Commande d'association d'un responsable a un apprenant.
 */
public record LinkGuardianCmd(
        LearnerId learnerId,
        UUID guardianId,
        String nom,
        String prenoms,
        String lien,
        String telephone,
        String email,
        boolean contactPrincipal,
        UUID actorId,
        String reason,
        String operation
) {
}
