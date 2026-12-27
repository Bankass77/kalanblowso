package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.CreateSubjectCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSubjectCmd;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import ml.kalanblowso.academicstructure.domain.model.Subject;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Cas d'usage de configuration des programmes pedagogiques.
 */
public interface ConfigureProgramUseCase {
    ProgramId creerProgramme(CreateProgramCmd cmd);
    void modifierProgramme(UpdateProgramCmd cmd);
    void supprimerProgramme(UUID programId);
    List<Program> listerProgrammes(String etablissementId);
    Program getProgramme(UUID programId);

    ProgramLevel ajouterNiveau(CreateProgramLevelCmd cmd);
    void modifierNiveau(UpdateProgramLevelCmd cmd);
    void supprimerNiveau(UUID programId, UUID levelId);
    List<ProgramLevel> listerNiveaux(UUID programId);

    void configurerCoefficient(ConfigureCoefficientCmd cmd);
    List<ProgramLevelSubject> listerCoefficients(UUID programLevelId);
    void supprimerCoefficient(UUID programLevelId, UUID subjectId);

    UUID creerMatiere(CreateSubjectCmd cmd);
    void modifierMatiere(UpdateSubjectCmd cmd);
    void supprimerMatiere(UUID subjectId);
    List<Subject> listerMatieres(String etablissementId);
}
