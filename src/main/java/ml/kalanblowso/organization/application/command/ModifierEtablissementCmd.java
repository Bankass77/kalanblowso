package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de modification d'un etablissement.
 */
public record ModifierEtablissementCmd(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        String adresse,
        Double latitude,
        Double longitude,
        Id typeEtablissementId,
        Id statutJuridiqueId,
        StatutEtablissement statut,
        UUID actorId,
        String reason,
        String operation
) {
}
