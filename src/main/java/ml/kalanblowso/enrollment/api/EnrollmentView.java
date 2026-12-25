package ml.kalanblowso.enrollment.api;

import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Vue publique d'une inscription (donnees exposees via l'API REST).
 */
public record EnrollmentView(
        EnrollmentId id,
        UUID learnerId,
        UUID schoolYearId,
        EnrollmentStatus statut,
        LocalDate dateInscription
) {
}
