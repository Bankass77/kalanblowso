package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupMembershipRepository;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.PedagogicalGroupMembershipEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.PedagogicalGroupMembershipJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PedagogicalGroupMembershipRepositoryAdapter implements PedagogicalGroupMembershipRepository {

    private final PedagogicalGroupMembershipJpaRepository jpaRepository;

    public PedagogicalGroupMembershipRepositoryAdapter(PedagogicalGroupMembershipJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<PedagogicalGroupMembership> findActiveByLearnerAndClass(UUID learnerId, UUID schoolClassId) {
        return jpaRepository.findActiveByLearnerAndClass(learnerId, schoolClassId).map(PedagogicalGroupMembershipEntity::toDomaine);
    }

    @Override
    public List<PedagogicalGroupMembership> findActiveByGroupId(PedagogicalGroupId groupId) {
        return jpaRepository.findByGroupIdAndActifTrue(groupId.getId()).stream().map(PedagogicalGroupMembershipEntity::toDomaine).toList();
    }

    @Override
    public void save(PedagogicalGroupMembership membership) {
        jpaRepository.save(new PedagogicalGroupMembershipEntity(membership.id(), membership.groupId().getId(), membership.learnerId(), membership.dateDebut(), membership.dateFin(), membership.actif()));
    }
}
