package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

/**
 * Cas d'usage de configuration des programmes pedagogiques.
 */
public interface ConfigureProgramUseCase {
    ProgramId creerProgramme(CreateProgramCmd cmd);

    void configurerCoefficient(ConfigureCoefficientCmd cmd);
}
