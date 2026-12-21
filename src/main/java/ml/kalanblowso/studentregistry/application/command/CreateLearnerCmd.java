package ml.kalanblowso.studentregistry.application.command;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.UUID;

/**
 * Commande de creation d'un apprenant.
 */
public record CreateLearnerCmd(
        java.util.UUID personneId,
        String matricule,
        boolean statutActif,
        UUID actorId,
        String reason,
        String operation
) {
}
