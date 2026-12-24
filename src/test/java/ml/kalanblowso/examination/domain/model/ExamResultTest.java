package ml.kalanblowso.examination.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExamResultTest {

    @Test
    void shouldCreateResultWithAllFields() {
        UUID campaignId = UUID.randomUUID();

        ExamResult result = new ExamResult(campaignId, "cand-1", "MATH-001", 14.5);

        assertThat(result.campaignId()).isEqualTo(campaignId);
        assertThat(result.candidateId()).isEqualTo("cand-1");
        assertThat(result.examCode()).isEqualTo("MATH-001");
        assertThat(result.score()).isEqualTo(14.5);
    }

    @Test
    void shouldRejectNullScore() {
        assertThatThrownBy(() -> new ExamResult(
                UUID.randomUUID(), "cand-1", "MATH-001", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCandidate() {
        assertThatThrownBy(() -> new ExamResult(
                UUID.randomUUID(), null, "MATH-001", 10.0))
                .isInstanceOf(NullPointerException.class);
    }
}
