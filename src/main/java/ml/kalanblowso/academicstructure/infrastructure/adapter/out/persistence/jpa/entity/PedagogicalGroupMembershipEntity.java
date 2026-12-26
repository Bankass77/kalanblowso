package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;

import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "pedagogical_group_membership")
public class PedagogicalGroupMembershipEntity {
    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "group_id", columnDefinition = "UUID", nullable = false)
    private UUID groupId;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public PedagogicalGroupMembershipEntity() {}

    public PedagogicalGroupMembershipEntity(UUID id, UUID groupId, UUID learnerId, LocalDate dateDebut, LocalDate dateFin, boolean actif) {
        this.id = id;
        this.groupId = groupId;
        this.learnerId = learnerId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.actif = actif;
    }

    public PedagogicalGroupMembership toDomaine() {
        return new PedagogicalGroupMembership(id, new PedagogicalGroupId(groupId), learnerId, dateDebut, dateFin, actif);
    }
}
