package ml.kalanblowso.examination.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExamResultTest {

    @Test
    void shouldRejectDuplicateResultForSameCandidateAndExam() {
        UUID campaignId = UUID.randomUUID();
        UUID candidateId = UUID.randomUUID();

        ExamResult existing = new ExamResult(
                campaignId,
                "CAND-001",
                "MATH-001",
                14.5
        );

        assertThatThrownBy(() -> new ExamResult(
                campaignId,
                "CAND-001",
                "MATH-001",
                16.0
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("doublon");
    }
}
