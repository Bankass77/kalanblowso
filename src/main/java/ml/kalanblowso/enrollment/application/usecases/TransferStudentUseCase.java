package ml.kalanblowso.enrollment.application.usecases;

import ml.kalanblowso.enrollment.application.command.TransferStudentCmd;

/**
 * Cas d'usage de transfert d'inscription.
 */
public interface TransferStudentUseCase {
    void transferer(TransferStudentCmd cmd);
}
