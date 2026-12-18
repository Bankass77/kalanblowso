package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de changement de statut d'un etablissement.
 */
public record ChangerStatutEtablissementCmd(
        Id id,
        StatutEtablissement statut,
        UUID actorId,
        String reason,
        String operation
) {
}
