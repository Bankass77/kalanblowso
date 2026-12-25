package ml.kalanblowso.schoolyear.application.command;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

/**
 * Commande d'ouverture (reouverture) d'une annee scolaire.
 */
public record OpenSchoolYearCmd(
        SchoolYearId id
) {
}
