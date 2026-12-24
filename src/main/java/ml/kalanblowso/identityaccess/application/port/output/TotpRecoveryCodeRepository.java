package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.util.List;
import java.util.Optional;

public interface TotpRecoveryCodeRepository {
    List<TotpRecoveryCode> findByAccountId(AccountId accountId);
    Optional<TotpRecoveryCode> findByAccountIdAndCodeHash(AccountId accountId, String codeHash);
    void saveAll(List<TotpRecoveryCode> codes);
    void save(TotpRecoveryCode code);
    void deleteByAccountId(AccountId accountId);
}
