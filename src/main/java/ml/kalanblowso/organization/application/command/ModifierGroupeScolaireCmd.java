package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de modification d'un groupe scolaire.
 */
public record ModifierGroupeScolaireCmd(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut,
        UUID actorId,
        String reason,
        String operation
) {
}
