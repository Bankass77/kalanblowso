package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.util.Optional;

public interface AccountCredentialRepository {
    Optional<AccountCredential> findByAccountId(AccountId accountId);
    Optional<AccountCredential> findByInvitationTokenHash(String invitationTokenHash);
    void save(AccountCredential credential);
}
