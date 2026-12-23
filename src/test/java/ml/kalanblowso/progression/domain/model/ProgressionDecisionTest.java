package ml.kalanblowso.progression.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProgressionDecisionTest {

    @Test
    void shouldNotMakeImplicitAutomaticDecision() {
        ProgressionDecisionStatus status = ProgressionDecisionStatus.PENDING;

        assertThat(status).isEqualTo(ProgressionDecisionStatus.PENDING);

        assertThatThrownBy(() -> new ProgressionDecision(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID().toString(),
                ProgressionDecisionStatus.APPROVED
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("validation humaine requise");
    }
}
