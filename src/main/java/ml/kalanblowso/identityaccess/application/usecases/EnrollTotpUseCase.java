package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.service.EnrolmentResult;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface EnrollTotpUseCase {
    EnrolmentResult enroll(AccountId accountId);
    void confirmEnrolment(AccountId accountId, String code);
    /** IA-09 : reset administrateur apres preuve d'identite, audite. */
    void adminReset(AccountId accountId, AccountId administratorId);
}
