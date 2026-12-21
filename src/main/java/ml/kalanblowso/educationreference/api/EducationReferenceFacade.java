package ml.kalanblowso.educationreference.api;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Facade publique du module educationreference.
 */
public interface EducationReferenceFacade {
    StudyLevelView findStudyLevel(ReferenceId id);
}
