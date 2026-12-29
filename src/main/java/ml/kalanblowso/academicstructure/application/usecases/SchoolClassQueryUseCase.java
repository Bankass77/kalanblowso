package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cas d'usage de lecture des classes scolaires.
 */
public interface SchoolClassQueryUseCase {

    Optional<SchoolClass> findSchoolClass(SchoolClassId id);

    List<SchoolClass> findClassesByEtablissement(UUID etablissementId, UUID schoolYearId);

    List<SchoolClass> findAll();
}
