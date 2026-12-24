package ml.kalanblowso.finance.infrastructure.adapter.in.rest;

import ml.kalanblowso.finance.application.command.CreateInvoiceCmd;
import ml.kalanblowso.finance.application.usecases.BillEnrollmentUseCase;
import ml.kalanblowso.finance.application.usecases.RecordPaymentUseCase;
import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinanceControllerTest {

    private static final UUID INVOICE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();

    private final InvoiceRepository repository = mock(InvoiceRepository.class);
    private final BillEnrollmentUseCase billUseCase = mock(BillEnrollmentUseCase.class);
    private final RecordPaymentUseCase recordUseCase = mock(RecordPaymentUseCase.class);
    private final FinanceAdapter adapter = new FinanceAdapter(billUseCase, recordUseCase, repository);

    @Test
    void shouldListUnpaidInvoicesForLearner() {
        // given une facture non payee pour cet apprenant
        Invoice invoice = new Invoice(
                new InvoiceId(INVOICE_ID), LEARNER_ID, BigDecimal.valueOf(50000),
                InvoiceStatus.EMIS, LocalDate.of(2025, 9, 1)
        );
        Invoice invoicePartielle = new Invoice(
                new InvoiceId(UUID.randomUUID()), LEARNER_ID, BigDecimal.valueOf(20000),
                InvoiceStatus.PARTIEL, LocalDate.of(2025, 9, 2)
        );
        when(repository.findByLearnerAndStatut(LEARNER_ID, InvoiceStatus.EMIS))
                .thenReturn(List.of(invoice));
        when(repository.findByLearnerAndStatut(LEARNER_ID, InvoiceStatus.PARTIEL))
                .thenReturn(List.of(invoicePartielle));

        // when GET /api/invoices?learner=X&status=UNPAID (EMIS + PARTIEL = non soldees)
        var response = adapter.listInvoices(LEARNER_ID, "UNPAID");

        // then 200 avec la liste complete des factures non soldees
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).id()).isEqualTo(new InvoiceId(INVOICE_ID));
    }

    @Test
    void shouldGetInvoiceById() {
        // given une facture existante
        Invoice invoice = new Invoice(
                new InvoiceId(INVOICE_ID), LEARNER_ID, BigDecimal.valueOf(50000),
                InvoiceStatus.EMIS, LocalDate.of(2025, 9, 1)
        );
        when(repository.findById(new InvoiceId(INVOICE_ID))).thenReturn(Optional.of(invoice));

        // when GET /api/invoices/{id}
        var response = adapter.getInvoice(INVOICE_ID.toString());

        // then 200 avec la vue
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().id()).isEqualTo(new InvoiceId(INVOICE_ID));
    }

    @Test
    void shouldReturn404WhenInvoiceUnknown() {
        when(repository.findById(any(InvoiceId.class))).thenReturn(Optional.empty());

        var response = adapter.getInvoice(INVOICE_ID.toString());

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldCreateInvoiceAndReturn201() {
        // when POST /api/invoices
        when(billUseCase.bill(any(CreateInvoiceCmd.class))).thenReturn(new InvoiceId(INVOICE_ID));

        var response = adapter.facturer(new CreateInvoiceCmd(LEARNER_ID, BigDecimal.valueOf(50000)));

        // then 201 avec Location
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getHeaders().getLocation())
                .isEqualTo(java.net.URI.create("/api/v1/invoices/" + INVOICE_ID));
    }

    @Test
    void shouldReturn400WhenLearnerMissing() {
        var response = adapter.listInvoices(null, "UNPAID");

        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }
}
