package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence;

import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la persistence Enrollment (vrai adaptateur JPA contre H2).
 */
@SpringBootTest
@Transactional
class EnrollmentPersistenceIntegrationTest {

    @Autowired
    private EnrollmentRepository repository;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();
    private static final UUID YEAR_ID = UUID.randomUUID();

    @Test
    void savePuisFindByIdDoitRetournerLaMemeInscription() {
        Enrollment inscription = new Enrollment(
                new EnrollmentId(ID_1), LEARNER_ID, YEAR_ID,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 1)
        );

        repository.save(inscription);

        Optional<Enrollment> retrouve = repository.findById(new EnrollmentId(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new EnrollmentId(ID_1));
        assertThat(retrouve.get().learnerId()).isEqualTo(LEARNER_ID);
        assertThat(retrouve.get().schoolYearId()).isEqualTo(YEAR_ID);
        assertThat(retrouve.get().statut()).isEqualTo(EnrollmentStatus.ACTIVE);
    }
}
