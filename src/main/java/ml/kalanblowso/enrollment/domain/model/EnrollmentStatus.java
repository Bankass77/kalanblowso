package ml.kalanblowso.enrollment.domain.model;

/**
 * Statut d'une inscription.
 * ACTIVE = validée/comptabilisée ; PENDING = dossier en attente (non compté).
 */
public enum EnrollmentStatus {
    PENDING,
    ACTIVE,
    CLOSED,
    TRANSFERRED,
    CANCELLED
}
