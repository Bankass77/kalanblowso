package ml.kalanblowso.enrollment.domain.model;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Agrégat Inscription. Un apprenant = une inscription active a la fois (règle d'unicite).
 */
public record Enrollment(
        EnrollmentId id,
        UUID learnerId,
        UUID schoolYearId,
        EnrollmentStatus statut,
        LocalDate dateInscription
) {
    public Enrollment {
        ModelValidation.requiredId(id, "L'identifiant");
        learnerId = ModelValidation.requiredId(learnerId, "L'apprenant");
        schoolYearId = ModelValidation.requiredId(schoolYearId, "L'annee scolaire");
        statut = ModelValidation.requiredId(statut, "Le statut");
        dateInscription = Objects.requireNonNull(dateInscription, "La date d'inscription est obligatoire");
    }

    /**
     * Verifie qu'aucune inscription active n'existe deja pour ce couple (apprenant, annee).
     */
    public static void verifierPasDeDoublon(List<Enrollment> existantes, Enrollment candidate) {
        if (candidate.statut() != EnrollmentStatus.ACTIVE) {
            return;
        }
        for (Enrollment existante : existantes) {
            if (existante.statut() == EnrollmentStatus.ACTIVE
                    && existante.learnerId().equals(candidate.learnerId())
                    && existante.schoolYearId().equals(candidate.schoolYearId())) {
                throw new DuplicateActiveEnrollmentException(
                        "Une inscription active existe deja pour cet apprenant dans cette annee scolaire");
            }
        }
    }

    public Enrollment valider() {
        if (this.statut == EnrollmentStatus.ACTIVE) {
            return this;
        }
        if (this.statut == EnrollmentStatus.CLOSED || this.statut == EnrollmentStatus.TRANSFERRED || this.statut == EnrollmentStatus.CANCELLED) {
            throw new IllegalStateException("Impossible de valider une inscription clôturée, transférée ou annulée");
        }
        return new Enrollment(id, learnerId, schoolYearId, EnrollmentStatus.ACTIVE, dateInscription);
    }

    public Enrollment annuler() {
        if (this.statut == EnrollmentStatus.CANCELLED) {
            return this;
        }
        if (this.statut == EnrollmentStatus.CLOSED || this.statut == EnrollmentStatus.TRANSFERRED) {
            throw new IllegalStateException("Impossible d'annuler une inscription clôturée ou transférée");
        }
        return new Enrollment(id, learnerId, schoolYearId, EnrollmentStatus.CANCELLED, dateInscription);
    }
}
