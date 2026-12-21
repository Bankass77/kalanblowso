package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.studentregistry.domain.model.Learner;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Learner.
 */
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

    public LearnerEntity() {
    }

    public LearnerEntity(UUID id, UUID personneId, String matricule, boolean statutActif) {
        this.id = id;
        this.personneId = personneId;
        this.matricule = matricule;
        this.statutActif = statutActif;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getPersonneId() { return personneId; }
    public void setPersonneId(UUID personneId) { this.personneId = personneId; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public boolean isStatutActif() { return statutActif; }
    public void setStatutActif(boolean statutActif) { this.statutActif = statutActif; }

    public Learner toDomaine() {
        return new Learner(
                new ml.kalanblowso.studentregistry.domain.vo.LearnerId(id),
                new ml.kalanblowso.studentregistry.domain.model.Person(personneId, "", ""),
                matricule, statutActif
        );
    }
}
