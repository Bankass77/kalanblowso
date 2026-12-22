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

    List<SchoolClassView> findClassesByEtablissement(UUID etablissementId, String anneeScolaire);
}
