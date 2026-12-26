package ml.kalanblowso.schoolyear.application.port.output;

import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SchoolYearRepository {
    Optional<SchoolYear> findById(SchoolYearId id);
    List<SchoolYear> findAll();
    List<SchoolYear> findByEtablissementId(UUID etablissementId);
    void save(SchoolYear schoolYear);
}
