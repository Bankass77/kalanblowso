package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Lien apprenant-responsable (table learner_guardian).
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "learner_guardian")
@IdClass(LearnerGuardianEntity.Pk.class)
public class LearnerGuardianEntity {

    @Id
    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Id
    @Column(name = "guardian_id", columnDefinition = "UUID", nullable = false)
    private UUID guardianId;

    public LearnerGuardianEntity(UUID learnerId, UUID guardianId) {
        this.learnerId = learnerId;
        this.guardianId = guardianId;
    }

    @Getter
    @NoArgsConstructor
    public static class Pk implements Serializable {
        private UUID learnerId;
        private UUID guardianId;

        public Pk(UUID learnerId, UUID guardianId) {
            this.learnerId = learnerId;
            this.guardianId = guardianId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Pk pk)) return false;
            return Objects.equals(learnerId, pk.learnerId) && Objects.equals(guardianId, pk.guardianId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(learnerId, guardianId);
        }
    }
}
