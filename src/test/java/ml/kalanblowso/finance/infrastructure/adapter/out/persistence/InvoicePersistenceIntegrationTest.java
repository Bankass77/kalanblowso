package ml.kalanblowso.finance.infrastructure.adapter.out.persistence;

import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la persistence Invoice (vrai adaptateur JPA contre H2).
 */
@SpringBootTest
@Transactional
class InvoicePersistenceIntegrationTest {

    @Autowired
    private InvoiceRepository repository;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();

    @Test
    void savePuisFindByIdDoitRetournerLaMemeFacture() {
        Invoice invoice = new Invoice(
                new InvoiceId(ID_1), LEARNER_ID, BigDecimal.valueOf(50000),
                InvoiceStatus.EMIS, LocalDate.of(2025, 9, 1)
        );

        repository.save(invoice);

        Optional<Invoice> retrouve = repository.findById(new InvoiceId(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new InvoiceId(ID_1));
        assertThat(retrouve.get().learnerId()).isEqualTo(LEARNER_ID);
        assertThat(retrouve.get().amount().compareTo(BigDecimal.valueOf(50000))).isZero();
        assertThat(retrouve.get().statut()).isEqualTo(InvoiceStatus.EMIS);
    }
}
