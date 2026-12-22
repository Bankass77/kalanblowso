package ml.kalanblowso.finance.application.usecases;

import ml.kalanblowso.finance.application.command.RecordPaymentCmd;

/**
 * Cas d'usage d'enregistrement de paiement.
 */
public interface RecordPaymentUseCase {
    void enregistrer(RecordPaymentCmd cmd);
}
