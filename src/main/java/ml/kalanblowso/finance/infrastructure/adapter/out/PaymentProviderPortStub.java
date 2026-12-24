package ml.kalanblowso.finance.infrastructure.adapter.out;

import ml.kalanblowso.finance.application.port.output.PaymentProviderPort;
import ml.kalanblowso.finance.domain.model.PaymentChannel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Stub temporaire du fournisseur de paiement (Orange Money / Moov Money a preciser).
 * Retourne une reference factice ; aucune ouverture de vraie connexion externe en V1.
 */
@Component
public class PaymentProviderPortStub implements PaymentProviderPort {
    @Override
    public String demandePaiement(UUID invoiceId, BigDecimal amount, PaymentChannel channel) {
        return "stub-paiement-" + invoiceId;
    }

    @Override
    public void notifierPaiement(UUID invoiceId, String referenceExterne, boolean reussi) {
        // noop: pas de notification reelle configuree en V1
    }
}
