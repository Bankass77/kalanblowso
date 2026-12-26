package ml.kalanblowso.enrollment.application.port.output;

import java.util.Optional;
import java.util.UUID;

/**
 * Port vers le module academicstructure.
 */
public interface AcademicStructurePort {
    boolean schoolClassExiste(UUID schoolClassId);
    Optional<ClassCapacityInfo> findClassCapacityForUpdate(UUID schoolClassId);

    record ClassCapacityInfo(UUID classId, int capacity) {}
}
