package ml.kalanblowso.schoolyear.application.command;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

/**
 * Commande de cloture d'une annee scolaire.
 */
public record CloseSchoolYearCmd(
        SchoolYearId id,
        String motif
) {
}
