package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PedagogicalGroupMembershipRepository {
    Optional<PedagogicalGroupMembership> findActiveByLearnerAndClass(UUID learnerId, UUID schoolClassId);
    List<PedagogicalGroupMembership> findActiveByGroupId(PedagogicalGroupId groupId);
    void save(PedagogicalGroupMembership membership);
}
