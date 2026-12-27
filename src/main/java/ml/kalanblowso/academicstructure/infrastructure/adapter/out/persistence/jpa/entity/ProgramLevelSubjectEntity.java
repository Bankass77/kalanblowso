package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entite JPA pour la liaison programme-niveau-matiere (program_level_subject).
 */
@Setter
@Getter
@Entity
@Table(name = "program_level_subject", uniqueConstraints = @UniqueConstraint(columnNames = {"program_level_id", "subject_id"}))
public class ProgramLevelSubjectEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "program_level_id", columnDefinition = "UUID", nullable = false)
    private UUID programLevelId;

    @Column(name = "subject_id", columnDefinition = "UUID", nullable = false)
    private UUID subjectId;

    @Column(name = "coefficient", precision = 4, scale = 2, nullable = false)
    private BigDecimal coefficient;

    public ProgramLevelSubjectEntity() {
    }

    public ProgramLevelSubjectEntity(UUID id, UUID programLevelId, UUID subjectId, BigDecimal coefficient) {
        this.id = id;
        this.programLevelId = programLevelId;
        this.subjectId = subjectId;
        this.coefficient = coefficient;
    }

    public ProgramLevelSubject toDomaine() {
        return new ProgramLevelSubject(id, programLevelId, subjectId, coefficient);
    }

    public static ProgramLevelSubjectEntity fromDomaine(ProgramLevelSubject pls) {
        return new ProgramLevelSubjectEntity(pls.id(), pls.programLevelId(), pls.subjectId(), pls.coefficient());
    }
}
