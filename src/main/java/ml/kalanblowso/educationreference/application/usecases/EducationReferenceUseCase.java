package ml.kalanblowso.educationreference.application.usecases;

import ml.kalanblowso.educationreference.api.StudyLevelView;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Cas d'usage referentiel educatif.
 */
public interface EducationReferenceUseCase {
    StudyLevelView findStudyLevel(ReferenceId id);
}
