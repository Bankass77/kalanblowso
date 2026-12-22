package ml.kalanblowso.finance.application.usecases;

import ml.kalanblowso.finance.application.command.RecordPaymentCmd;
import ml.kalanblowso.finance.application.port.input.RecordPaymentInputPort;
import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.application.port.output.PaymentProviderPort;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.model.PaymentChannel;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecordPaymentServiceTest {

    private static final UUID INVOICE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();

    @Mock
    private InvoiceRepository repository;

    @Mock
    private PaymentProviderPort provider;

    @InjectMocks
    private RecordPaymentInputPort service;

    @Test
    void shouldMarkInvoiceAsPaidWhenAmountCovered() {
        // given facture de 50000 emise
        Invoice invoice = new Invoice(
                new InvoiceId(INVOICE_ID), LEARNER_ID, BigDecimal.valueOf(50000),
                InvoiceStatus.EMIS, LocalDate.of(2025, 9, 1)
        );
        when(repository.findById(new InvoiceId(INVOICE_ID))).thenReturn(Optional.of(invoice));
        when(provider.demandePaiement(INVOICE_ID, BigDecimal.valueOf(50000), PaymentChannel.ORANGE_MONEY))
                .thenReturn("ref-1");

        // when enregistrer un paiement de 50000
        service.enregistrer(new RecordPaymentCmd(
                new InvoiceId(INVOICE_ID), BigDecimal.valueOf(50000),
                PaymentChannel.ORANGE_MONEY, "ref-1"));

        // then facture passee en PAYE et persistee
        verify(repository).save(argThat((ArgumentMatcher<Invoice>) i ->
                i.statut() == InvoiceStatus.PAYE
                        && i.id().equals(new InvoiceId(INVOICE_ID))
                        && i.amount().compareTo(BigDecimal.valueOf(50000)) == 0));
    }

    @Test
    void shouldMarkInvoiceAsPartielWhenPartialPayment() {
        // given facture de 50000 emise
        Invoice invoice = new Invoice(
                new InvoiceId(INVOICE_ID), LEARNER_ID, BigDecimal.valueOf(50000),
                InvoiceStatus.EMIS, LocalDate.of(2025, 9, 1)
        );
        when(repository.findById(new InvoiceId(INVOICE_ID))).thenReturn(Optional.of(invoice));

        // when paiement partiel de 20000
        service.enregistrer(new RecordPaymentCmd(
                new InvoiceId(INVOICE_ID), BigDecimal.valueOf(20000),
                PaymentChannel.MOOV_MONEY, "ref-2"));

        // then facture passee en PARTIEL
        verify(repository).save(argThat((ArgumentMatcher<Invoice>) i ->
                i.statut() == InvoiceStatus.PARTIEL
                        && i.id().equals(new InvoiceId(INVOICE_ID))));
    }
}
