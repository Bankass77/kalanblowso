package ml.kalanblowso.studentregistry.domain.model;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearnerTest {

    @Test
    void devraitRejeterPersonneNulle() {
        LearnerId learnerId = new LearnerId(UUID.randomUUID());
        assertThatThrownBy(() -> {
            new Learner(
                    learnerId, null, "MAT-001", true
            );
        })
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La personne");
    }

    @Test
    void devraitCreerApprenantValide() {
        LearnerId id = new LearnerId(UUID.randomUUID());
        Learner learner = new Learner(
                id, new Person(UUID.randomUUID(), "Jean", "Dupont"), "MAT-001", true
        );

        assertThat(learner.id()).isEqualTo(id);
        assertThat(learner.matricule()).isEqualTo("MAT-001");
        assertThat(learner.statutActif()).isTrue();
    }
}
