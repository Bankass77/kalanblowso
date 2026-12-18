package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * Commande de creation d'un rattachement geographique etablissement <-> commune.
 */
public record CreerRattachementGeographiqueEtablissementCmd(
        Id etablissementId,
        Id communeId,
        LocalDate debut,
        LocalDate fin
) {
}
