package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.RoleAssignmentJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.RoleAssignmentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RoleAssignmentRepositoryAdapter implements RoleAssignmentRepository {

    private final RoleAssignmentJpaRepository roleAssignmentJpaRepository;

    public RoleAssignmentRepositoryAdapter(RoleAssignmentJpaRepository roleAssignmentJpaRepository) {
        this.roleAssignmentJpaRepository = roleAssignmentJpaRepository;
    }

    @Override
    public void save(RoleAssignment roleAssignment) {
        roleAssignmentJpaRepository.save(new RoleAssignmentJpaEntity(
                UUID.randomUUID(),
                roleAssignment.accountId().getId(),
                roleAssignment.role(),
                roleAssignment.scopeType(),
                roleAssignment.scopeId(),
                roleAssignment.validFrom(),
                roleAssignment.validTo()));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteByAccountId(AccountId accountId) {
        roleAssignmentJpaRepository.deleteByAccountId(accountId.getId());
    }

    @Override
    public List<RoleAssignment> findByAccountId(AccountId accountId) {
        return roleAssignmentJpaRepository.findByAccountId(accountId.getId()).stream()
                .map(RoleAssignmentJpaEntity::toDomaine)
                .toList();
    }
}
