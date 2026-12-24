package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.TotpRecoveryCodeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TotpRecoveryCodeJpaRepository extends JpaRepository<TotpRecoveryCodeJpaEntity, UUID> {
    List<TotpRecoveryCodeJpaEntity> findByAccountId(UUID accountId);
    Optional<TotpRecoveryCodeJpaEntity> findByAccountIdAndCodeHash(UUID accountId, String codeHash);
    void deleteByAccountId(UUID accountId);
}
