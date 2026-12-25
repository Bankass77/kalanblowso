package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.TotpCredentialJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TotpCredentialJpaRepository extends JpaRepository<TotpCredentialJpaEntity, UUID> {
}
