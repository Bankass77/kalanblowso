package ml.kalanblowso.progression.domain.model;

import com.github.dockerjava.zerodep.shaded.org.apache.hc.core5.function.Supplier;
import org.assertj.core.api.ThrowableAssert;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProgressionDecisionTest {

    public static final UUID RANDOM_UUID = UUID.randomUUID();
    public static final ProgressionDecisionStatus PROGRESSION_DECISION_STATUS = ProgressionDecisionStatus.APPROVED;

    @Test
    void shouldNotMakeImplicitAutomaticDecision() {
        ProgressionDecisionStatus status = ProgressionDecisionStatus.PENDING;

        assertThat(status).isEqualTo(ProgressionDecisionStatus.PENDING);

        Supplier<ThrowableAssert.ThrowingCallable> throwingCallableSupplier = () -> () -> new ProgressionDecision(
                RANDOM_UUID,
                RANDOM_UUID,
                RANDOM_UUID.toString(),
                PROGRESSION_DECISION_STATUS
        );
        assertThatThrownBy(throwingCallableSupplier.get())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("validation humaine requise");
    }
}
