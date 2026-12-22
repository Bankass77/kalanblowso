package ml.kalanblowso.schoolyear.application.usecases;

import ml.kalanblowso.schoolyear.application.command.OpenSchoolYearCmd;

/**
 * Cas d'usage d'ouverture (reouverture) d'annee scolaire.
 */
public interface OpenSchoolYearUseCase {
    void ouvrir(OpenSchoolYearCmd cmd);
}
