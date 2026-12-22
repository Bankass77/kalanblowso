package ml.kalanblowso.enrollment.application.port.output;

import java.util.UUID;

/**
 * Port vers le module academicstructure (acces uniquement via son API publique).
 * Implemente par un adaptateur appelant les facades externes (Tache 17).
 */
public interface AcademicStructurePort {
    boolean schoolClassExiste(UUID schoolClassId);
}
