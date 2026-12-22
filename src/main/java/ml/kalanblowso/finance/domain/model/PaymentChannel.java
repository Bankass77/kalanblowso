package ml.kalanblowso.finance.domain.model;

/**
 * Canal de paiement (abonnement mobile money, espece, virement).
 * Canaux concretes (Orange Money, Moov Money) derives via le port PaymentProviderPort.
 */
public enum PaymentChannel {
    ORANGE_MONEY,
    MOOV_MONEY,
    ESPECE,
    VIREMENT
}
