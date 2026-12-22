package ml.kalanblowso.schoolyear.api;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.util.Optional;

/**
 * Facade publique du module schoolyear.
 */
public interface SchoolYearFacade {
    Optional<SchoolYearView> findSchoolYear(SchoolYearId id);
}
