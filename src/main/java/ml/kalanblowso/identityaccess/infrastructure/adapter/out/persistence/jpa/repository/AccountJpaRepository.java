package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.AccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, UUID> {
    Optional<AccountJpaEntity> findByLogin(String login);
    boolean existsByLogin(String login);
    List<AccountJpaEntity> findByPersonRefTypeAndPersonRefId(String personRefType, UUID personRefId);
}
