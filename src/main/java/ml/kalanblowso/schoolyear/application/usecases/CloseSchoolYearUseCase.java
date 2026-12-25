package ml.kalanblowso.schoolyear.application.usecases;

import ml.kalanblowso.schoolyear.application.command.CloseSchoolYearCmd;

/**
 * Cas d'usage de cloture d'annee scolaire.
 */
public interface CloseSchoolYearUseCase {
    void fermer(CloseSchoolYearCmd cmd);
}
