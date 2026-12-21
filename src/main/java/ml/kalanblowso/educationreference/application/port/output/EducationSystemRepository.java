package ml.kalanblowso.educationreference.application.port.output;

import ml.kalanblowso.educationreference.domain.model.EducationSystem;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

import java.util.Optional;

public interface EducationSystemRepository {
    Optional<EducationSystem> findById(ReferenceId id);
    Optional<EducationSystem> findByCode(String code);
    void save(EducationSystem system);
}
