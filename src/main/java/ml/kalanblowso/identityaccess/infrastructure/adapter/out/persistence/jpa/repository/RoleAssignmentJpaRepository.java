package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.RoleAssignmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoleAssignmentJpaRepository extends JpaRepository<RoleAssignmentJpaEntity, UUID> {
    List<RoleAssignmentJpaEntity> findByAccountId(UUID accountId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("delete from RoleAssignmentJpaEntity e where e.accountId = :accountId")
    void deleteByAccountId(@org.springframework.data.repository.query.Param("accountId") UUID accountId);
}
