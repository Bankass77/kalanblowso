package ml.kalanblowso.schoolyear.application.port.output;

import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.util.Optional;

public interface SchoolYearRepository {
    Optional<SchoolYear> findById(SchoolYearId id);
    void save(SchoolYear schoolYear);
}
