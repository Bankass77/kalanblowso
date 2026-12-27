package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.Subject;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour Subject.
 */
@Setter
@Getter
@Entity
@Table(name = "subject", uniqueConstraints = @UniqueConstraint(columnNames = {"etablissement_id", "code"}))
public class SubjectEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "obligatoire", nullable = false)
    private boolean obligatoire;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "coefficient", columnDefinition = "double precision")
    private Double coefficient;

    public SubjectEntity() {
    }

    public SubjectEntity(UUID id, String code, String libelle, boolean obligatoire,
                         boolean actif, UUID etablissementId, Double coefficient) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.obligatoire = obligatoire;
        this.actif = actif;
        this.etablissementId = etablissementId;
        this.coefficient = coefficient;
    }

    public Subject toDomaine() {
        return new Subject(
                id, code, libelle, obligatoire, actif, etablissementId, coefficient
        );
    }

    public static SubjectEntity fromDomaine(Subject subject) {
        return new SubjectEntity(
                subject.id(), subject.code(), subject.libelle(), subject.obligatoire(),
                subject.actif(), subject.etablissementId(), subject.coefficient()
        );
    }
}
