package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.AccountCredentialJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountCredentialJpaRepository extends JpaRepository<AccountCredentialJpaEntity, UUID> {
    Optional<AccountCredentialJpaEntity> findByInvitationTokenHash(String invitationTokenHash);
}
