package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.enrollment.domain.model.ClassAssignment;

import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "class_assignment")
public class ClassAssignmentEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "enrollment_id", columnDefinition = "UUID", nullable = false)
    private UUID enrollmentId;

    @Column(name = "school_class_id", columnDefinition = "UUID", nullable = false)
    private UUID schoolClassId;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public ClassAssignmentEntity() {}

    public static ClassAssignmentEntity fromDomaine(ClassAssignment a) {
        ClassAssignmentEntity e = new ClassAssignmentEntity();
        e.id = a.id();
        e.enrollmentId = a.enrollmentId();
        e.schoolClassId = a.schoolClassId();
        e.dateDebut = a.dateDebut();
        e.dateFin = a.dateFin();
        e.actif = a.actif();
        return e;
    }

    public ClassAssignment toDomaine() {
        return new ClassAssignment(id, enrollmentId, schoolClassId, dateDebut, dateFin, actif);
    }
}
