package ml.kalanblowso.enrollment.application.port.output;

import java.util.UUID;

/**
 * Port vers le module schoolyear (acces uniquement via son API publique).
 * Implemente par un adaptateur appelant les facades externes (Tache 17).
 */
public interface SchoolYearPort {
    boolean schoolYearExiste(UUID schoolYearId);
    boolean estCloturee(UUID schoolYearId);
}
