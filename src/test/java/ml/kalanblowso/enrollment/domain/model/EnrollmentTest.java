package ml.kalanblowso.enrollment.domain.model;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.util.UUID;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;

class EnrollmentTest {

    @Test
    void valider_transitionsPendingToActive() {
        Enrollment pending = new Enrollment(new EnrollmentId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), EnrollmentStatus.PENDING, LocalDate.now());
        Enrollment validated = pending.valider();
        assertThat(validated.statut()).isEqualTo(EnrollmentStatus.ACTIVE);
    }

    @Test
    void valider_rejectsClosedEnrollment() {
        Enrollment closed = new Enrollment(new EnrollmentId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), EnrollmentStatus.CLOSED, LocalDate.now());
        assertThatThrownBy(closed::valider).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void annuler_transitionsPendingToCancelled() {
        Enrollment pending = new Enrollment(new EnrollmentId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), EnrollmentStatus.PENDING, LocalDate.now());
        assertThat(pending.annuler().statut()).isEqualTo(EnrollmentStatus.CANCELLED);
    }

    @Test
    void valider_rejectsCancelledEnrollment() {
        Enrollment cancelled = new Enrollment(new EnrollmentId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(), EnrollmentStatus.CANCELLED, LocalDate.now());
        assertThatThrownBy(cancelled::valider).isInstanceOf(IllegalStateException.class);
    }
}
