package ml.kalanblowso.enrollment.domain.model;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentTest {

    @Test
    void shouldRejectDuplicateActiveEnrollmentForSameLearner() {
        // given une inscription active existante pour cet apprenant et cette annee
        UUID learnerId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        Enrollment existante = new Enrollment(
                new EnrollmentId(UUID.randomUUID()), learnerId, yearId,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 1)
        );
        Enrollment enDouble = new Enrollment(
                new EnrollmentId(UUID.randomUUID()), learnerId, yearId,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 2)
        );

        List<Enrollment> existingEnrollments = List.of(existante);
        // when nouvelle inscription active meme apprenant + annee
        // then refus (règle d'unicite)
        assertThatThrownBy(() -> Enrollment.verifierPasDeDoublon(existingEnrollments, enDouble))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("active");
    }
}
