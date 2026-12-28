package ml.kalanblowso.schoolyear.api;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.util.Optional;

/**
 * Facade publique du module schoolyear.
 */
public interface SchoolYearFacade {
    Optional<SchoolYearView> findSchoolYear(SchoolYearId id);

    default Optional<SchoolYearView> findSchoolYearById(java.util.UUID id) {
        return findSchoolYear(new SchoolYearId(id));
    }
}
