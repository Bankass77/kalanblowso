package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Commande de creation d'un rattachement géographique etablissement <-> commune.
 */
public record CreerRattachementGeographiqueEtablissementCmd(
        Id etablissementId,
        Id communeId,
        LocalDate debut,
        LocalDate fin,
        UUID actorId,
        String reason,
        String operation
) {
}
