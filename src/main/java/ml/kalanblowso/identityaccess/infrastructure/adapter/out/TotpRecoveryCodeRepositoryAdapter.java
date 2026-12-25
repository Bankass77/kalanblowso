package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.TotpRecoveryCodeRepository;
import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.TotpRecoveryCodeJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.TotpRecoveryCodeJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TotpRecoveryCodeRepositoryAdapter implements TotpRecoveryCodeRepository {

    private final TotpRecoveryCodeJpaRepository recoveryCodeJpaRepository;

    public TotpRecoveryCodeRepositoryAdapter(TotpRecoveryCodeJpaRepository recoveryCodeJpaRepository) {
        this.recoveryCodeJpaRepository = recoveryCodeJpaRepository;
    }

    @Override
    public List<TotpRecoveryCode> findByAccountId(AccountId accountId) {
        return recoveryCodeJpaRepository.findByAccountId(accountId.getId()).stream()
                .map(TotpRecoveryCodeJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public Optional<TotpRecoveryCode> findByAccountIdAndCodeHash(AccountId accountId, String codeHash) {
        return recoveryCodeJpaRepository.findByAccountIdAndCodeHash(accountId.getId(), codeHash)
                .map(TotpRecoveryCodeJpaEntity::toDomaine);
    }

    @Override
    public void saveAll(List<TotpRecoveryCode> codes) {
        codes.forEach(this::save);
    }

    @Override
    @Transactional
    public void save(TotpRecoveryCode code) {
        TotpRecoveryCodeJpaEntity existing = recoveryCodeJpaRepository
                .findByAccountIdAndCodeHash(code.accountId().getId(), code.codeHash())
                .orElse(null);
        if (existing != null) {
            existing.setUsedAt(code.usedAt());
            recoveryCodeJpaRepository.save(existing);
        } else {
            recoveryCodeJpaRepository.save(new TotpRecoveryCodeJpaEntity(
                    UUID.randomUUID(), code.accountId().getId(), code.codeHash(), code.usedAt()));
        }
    }

    @Override
    @Transactional
    public void deleteByAccountId(AccountId accountId) {
        recoveryCodeJpaRepository.deleteByAccountId(accountId.getId());
    }
}
