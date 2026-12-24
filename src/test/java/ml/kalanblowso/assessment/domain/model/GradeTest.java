package ml.kalanblowso.assessment.domain.model;

import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GradeTest {

    @Test
    void shouldRejectGradeOutsideScaleBounds() {
        GradingScale scale = new GradingScale(UUID.randomUUID(), 0, 20);
        GradeId gradeId = new GradeId(UUID.randomUUID());
        EvaluationId evaluationId = new EvaluationId(UUID.randomUUID());
        UUID learnerId = UUID.randomUUID();
        assertThatThrownBy(() -> {
            new Grade(
                    gradeId,
                    evaluationId,
                    learnerId,
                    25,
                    GradeStatus.NORMAL,
                    scale
            );
        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("hors echelle");
    }

    @Test
    void shouldHandleAbsentDispensedNotEvaluated() {
        Grade absent = new Grade(
                new GradeId(UUID.randomUUID()),
                new EvaluationId(UUID.randomUUID()),
                UUID.randomUUID(),
                null,
                GradeStatus.ABSENT,
                new GradingScale(UUID.randomUUID(), 0, 20)
        );
        assertThat(absent.value()).isNull();

        Grade dispensed = new Grade(
                new GradeId(UUID.randomUUID()),
                new EvaluationId(UUID.randomUUID()),
                UUID.randomUUID(),
                null,
                GradeStatus.DISPENSED,
                new GradingScale(UUID.randomUUID(), 0, 20)
        );
        assertThat(dispensed.value()).isNull();

        Grade notEvaluated = new Grade(
                new GradeId(UUID.randomUUID()),
                new EvaluationId(UUID.randomUUID()),
                UUID.randomUUID(),
                null,
                GradeStatus.NON_EVALUATED,
                new GradingScale(UUID.randomUUID(), 0, 20)
        );
        assertThat(notEvaluated.value()).isNull();
    }
}
