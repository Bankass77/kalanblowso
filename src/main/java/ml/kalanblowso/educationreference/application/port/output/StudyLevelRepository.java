package ml.kalanblowso.educationreference.application.port.output;

import ml.kalanblowso.educationreference.domain.model.StudyLevel;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

import java.util.Optional;

public interface StudyLevelRepository {
    Optional<StudyLevel> findById(ReferenceId id);
    void save(StudyLevel studyLevel);
}
