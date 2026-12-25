package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.ActivateAccountCmd;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface AccountActivationUseCase {
    /** Emet une invitation (token en clair retourne une seule fois, jamais persiste). */
    String issueInvitation(AccountId accountId);
    /** Active le compte via le token d'invitation : usage unique, expiration 72 h (IA-10). */
    void activate(ActivateAccountCmd cmd);
}
