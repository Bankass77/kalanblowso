package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de changement de statut d'un groupe scolaire.
 */
public record ChangerStatutGroupeScolaireCmd(
        Id id,
        StatutGroupeScolaire statut
) {
}
