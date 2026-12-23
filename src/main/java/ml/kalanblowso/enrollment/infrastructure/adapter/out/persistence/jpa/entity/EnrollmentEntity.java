package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour Enrollment.
 */
@Setter
@Getter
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

    public Enrollment toDomaine() {
        return new Enrollment(
                new EnrollmentId(id),
                learnerId, schoolYearId, statut, dateInscription
        );
    }
}
