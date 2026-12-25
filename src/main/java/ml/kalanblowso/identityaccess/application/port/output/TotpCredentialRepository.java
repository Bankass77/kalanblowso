package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.util.Optional;

public interface TotpCredentialRepository {
    Optional<TotpCredential> findByAccountId(AccountId accountId);
    void save(TotpCredential credential);
    void deleteByAccountId(AccountId accountId);
}
