package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SchoolClassRepository {
    Optional<SchoolClass> findById(SchoolClassId id);
    List<SchoolClass> findByEtablissementId(UUID etablissementId);
    List<SchoolClass> findAll();
    void save(SchoolClass schoolClass);
}
