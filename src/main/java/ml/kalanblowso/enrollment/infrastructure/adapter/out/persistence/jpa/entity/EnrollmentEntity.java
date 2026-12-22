package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour Enrollment.
 */
@Entity
@Table(name = "enrollment")
public class EnrollmentEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "school_year_id", columnDefinition = "UUID", nullable = false)
    private UUID schoolYearId;

    @Column(name = "statut", nullable = false)
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus statut;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    public EnrollmentEntity() {
    }

    public EnrollmentEntity(UUID id, UUID learnerId, UUID schoolYearId,
                            EnrollmentStatus statut, LocalDate dateInscription) {
        this.id = id;
        this.learnerId = learnerId;
        this.schoolYearId = schoolYearId;
        this.statut = statut;
        this.dateInscription = dateInscription;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getLearnerId() { return learnerId; }
    public void setLearnerId(UUID learnerId) { this.learnerId = learnerId; }
    public UUID getSchoolYearId() { return schoolYearId; }
    public void setSchoolYearId(UUID schoolYearId) { this.schoolYearId = schoolYearId; }
    public EnrollmentStatus getStatut() { return statut; }
    public void setStatut(EnrollmentStatus statut) { this.statut = statut; }
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }

    public Enrollment toDomaine() {
        return new Enrollment(
                new ml.kalanblowso.enrollment.domain.vo.EnrollmentId(id),
                learnerId, schoolYearId, statut, dateInscription
        );
    }
}
