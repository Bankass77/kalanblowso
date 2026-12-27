package ml.kalanblowso.academicstructure.application.port.output;

import java.util.Optional;
import java.util.UUID;

public interface SchoolClassConstraints {
    long countActiveEnrollments(UUID schoolClassId);
    Optional<UUID> findSchoolYearEtablissementId(UUID schoolYearId);
}
