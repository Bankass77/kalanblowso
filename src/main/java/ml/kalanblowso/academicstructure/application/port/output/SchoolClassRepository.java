package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.Optional;

public interface SchoolClassRepository {
    Optional<SchoolClass> findById(SchoolClassId id);
    void save(SchoolClass schoolClass);
}
