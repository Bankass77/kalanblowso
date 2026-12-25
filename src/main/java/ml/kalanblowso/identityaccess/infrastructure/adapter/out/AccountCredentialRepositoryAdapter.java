package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.AccountCredentialJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.AccountCredentialJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class AccountCredentialRepositoryAdapter implements AccountCredentialRepository {

    private final AccountCredentialJpaRepository credentialJpaRepository;

    public AccountCredentialRepositoryAdapter(AccountCredentialJpaRepository credentialJpaRepository) {
        this.credentialJpaRepository = credentialJpaRepository;
    }

    @Override
    public Optional<AccountCredential> findByAccountId(AccountId accountId) {
        return credentialJpaRepository.findById(accountId.getId()).map(AccountCredentialJpaEntity::toDomaine);
    }

    @Override
    public Optional<AccountCredential> findByInvitationTokenHash(String invitationTokenHash) {
        return credentialJpaRepository.findByInvitationTokenHash(invitationTokenHash)
                .map(AccountCredentialJpaEntity::toDomaine);
    }

    @Override
    @Transactional
    public void save(AccountCredential credential) {
        AccountCredentialJpaEntity entity = credentialJpaRepository
                .findById(credential.accountId().getId())
                .orElseGet(AccountCredentialJpaEntity::new);
        entity.setAccountId(credential.accountId().getId());
        entity.setPasswordHash(credential.passwordHash());
        entity.setFailedAttempts(credential.failedAttempts());
        entity.setLockedUntil(credential.lockedUntil());
        entity.setInvitationTokenHash(credential.invitationTokenHash());
        entity.setInvitationExpiresAt(credential.invitationExpiresAt());
        credentialJpaRepository.save(entity);
    }
}
