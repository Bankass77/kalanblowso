package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.TotpCredentialJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.TotpCredentialJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class TotpCredentialRepositoryAdapter implements TotpCredentialRepository {

    private final TotpCredentialJpaRepository credentialJpaRepository;

    public TotpCredentialRepositoryAdapter(TotpCredentialJpaRepository credentialJpaRepository) {
        this.credentialJpaRepository = credentialJpaRepository;
    }

    @Override
    public Optional<TotpCredential> findByAccountId(AccountId accountId) {
        return credentialJpaRepository.findById(accountId.getId()).map(TotpCredentialJpaEntity::toDomaine);
    }

    @Override
    @Transactional
    public void save(TotpCredential credential) {
        TotpCredentialJpaEntity entity = credentialJpaRepository
                .findById(credential.accountId().getId())
                .orElseGet(TotpCredentialJpaEntity::new);
        entity.setAccountId(credential.accountId().getId());
        entity.setEncryptedSecret(credential.encryptedSecret());
        entity.setActive(credential.active());
        entity.setLastAcceptedStep(credential.lastAcceptedStep());
        entity.setFailedAttempts(credential.failedAttempts());
        entity.setLockedUntil(credential.lockedUntil());
        credentialJpaRepository.save(entity);
    }

    @Override
    public void deleteByAccountId(AccountId accountId) {
        credentialJpaRepository.deleteById(accountId.getId());
    }
}
