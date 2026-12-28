package ml.kalanblowso.academicstructure.api;

import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Facade publique du module academicstructure.
 */
public interface AcademicStructureFacade {
    Optional<SchoolClassView> findSchoolClass(SchoolClassId id);

    List<SchoolClassView> findClassesByEtablissement(UUID etablissementId, UUID schoolYearId);

    Optional<SubjectScheduleView> findSubjectScheduleInfo(UUID subjectId);

    default Optional<SchoolClassView> findSchoolClassById(UUID id) {
        return findSchoolClass(new ml.kalanblowso.academicstructure.domain.vo.SchoolClassId(id));
    }

    boolean schoolClassExists(UUID classId);

    Optional<ClassCapacityView> findClassCapacityForUpdate(UUID classId);
}
