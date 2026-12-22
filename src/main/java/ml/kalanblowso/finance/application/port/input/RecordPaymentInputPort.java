package ml.kalanblowso.finance.application.port.input;

import ml.kalanblowso.finance.application.command.RecordPaymentCmd;
import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.application.port.output.PaymentProviderPort;
import ml.kalanblowso.finance.application.usecases.RecordPaymentUseCase;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class RecordPaymentInputPort implements RecordPaymentUseCase {

    private final InvoiceRepository invoiceRepository;
    private final PaymentProviderPort provider;

    public RecordPaymentInputPort(InvoiceRepository invoiceRepository,
                                  PaymentProviderPort provider) {
        this.invoiceRepository = invoiceRepository;
        this.provider = provider;
    }

    @Override
    public void enregistrer(RecordPaymentCmd cmd) {
        Invoice invoice = invoiceRepository.findById(cmd.invoiceId())
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable : " + cmd.invoiceId()));

        BigDecimal restant = invoice.amount().subtract(cmd.amount());
        InvoiceStatus nextStatut = restant.signum() <= 0 ? InvoiceStatus.PAYE : InvoiceStatus.PARTIEL;
        Invoice miseAJour = new Invoice(
                invoice.id(), invoice.learnerId(), invoice.amount(), nextStatut, invoice.dateEmission()
        );

        // Paiement externe non bloquant : l'echec du fournisseur ne fait pas echequer la transaction metier.
        try {
            provider.demandePaiement(invoice.id().getId(), cmd.amount(), cmd.channel());
        } catch (Exception e) {
            // livreur marque le paiement en echec pour reprise (delivery FAILED) - hors portee de ce service
        }

        invoiceRepository.save(miseAJour);
    }
}
