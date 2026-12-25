package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StudyLevelTest {

    @Test
    void devraitRejeterCycleNul() {
        ReferenceId referenceId = new ReferenceId(UUID.randomUUID());
        assertThatThrownBy(() -> {

            new StudyLevel(
                    referenceId, null, "6e annee", 6, true
            );
        })
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Le cycle");
    }

    @Test
    void devraitCreerNiveauValide() {
        ReferenceId cycleId = new ReferenceId(UUID.randomUUID());
        StudyLevel niveau = new StudyLevel(
                new ReferenceId(UUID.randomUUID()), cycleId, "6e annee", 6, true
        );

        assertThat(niveau.libelle()).isEqualTo("6e annee");
        assertThat(niveau.ordre()).isEqualTo(6);
        assertThat(niveau.cycleId()).isEqualTo(cycleId);
        assertThat(niveau.actif()).isTrue();
    }
}
