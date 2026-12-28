package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.model.Person;
import ml.kalanblowso.studentregistry.domain.model.Sexe;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Learner.
 */
@Setter
@Getter
@Entity
@Table(name = "learner", uniqueConstraints = @UniqueConstraint(columnNames = "matricule"))
public class LearnerEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "personne_id", columnDefinition = "UUID", nullable = false)
    private UUID personneId;

    @Column(name = "matricule", nullable = false, unique = true)
    private String matricule;

    @Column(name = "statut_actif", nullable = false)
    private boolean statutActif;

    @Column(name = "sex")
    private String sex;

    public LearnerEntity() {
    }

    public LearnerEntity(UUID id, UUID personneId, String matricule, boolean statutActif) {
        this(id, personneId, matricule, statutActif, "NON_RENSEIGNE");
    }

    public LearnerEntity(UUID id, UUID personneId, String matricule, boolean statutActif, String sex) {
        this.id = id;
        this.personneId = personneId;
        this.matricule = matricule;
        this.statutActif = statutActif;
        this.sex = sex;
    }

    public Learner toDomaine() {
        return toDomaine(java.util.Set.of());
    }

    public Learner toDomaine(Set<UUID> responsableIds) {
        return new Learner(
                new LearnerId(id),
                new Person(personneId, "", ""),
                matricule,
                statutActif,
                responsableIds,
              Sexe.ofNullable(sex)
        );
    }
}
