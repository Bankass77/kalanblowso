package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface VerifyTotpUseCase {
    boolean verify(AccountId accountId, String code);
    boolean verifyRecoveryCode(AccountId accountId, String recoveryCode);
}
