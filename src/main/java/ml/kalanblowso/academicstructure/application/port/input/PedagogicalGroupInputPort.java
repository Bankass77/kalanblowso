package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupMembershipRepository;
import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupRepository;
import ml.kalanblowso.academicstructure.application.usecases.PedagogicalGroupUseCase;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PedagogicalGroupInputPort implements PedagogicalGroupUseCase {

    private final PedagogicalGroupRepository groupRepository;
    private final PedagogicalGroupMembershipRepository membershipRepository;

    public PedagogicalGroupInputPort(PedagogicalGroupRepository groupRepository,
                                     PedagogicalGroupMembershipRepository membershipRepository) {
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    public PedagogicalGroupId createGroup(SchoolClassId classId, String code, String libelle) {
        PedagogicalGroup group = new PedagogicalGroup(PedagogicalGroupId.generate(), classId, code, libelle, true);
        groupRepository.save(group);
        return group.id();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedagogicalGroup> listByClass(SchoolClassId classId) {
        return groupRepository.findBySchoolClassId(classId);
    }

    @Override
    public UUID assignLearner(PedagogicalGroupId groupId, UUID learnerId) {
        PedagogicalGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Groupe pédagogique introuvable"));
        membershipRepository.findActiveByLearnerAndClass(learnerId, group.schoolClassId().getId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("Cet élève appartient déjà à un groupe pédagogique actif pour cette classe (règle A5)");
                });
        UUID id = UUID.randomUUID();
        membershipRepository.save(new PedagogicalGroupMembership(id, groupId, learnerId, LocalDate.now(), null, true));
        return id;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedagogicalGroupMembership> listMembers(PedagogicalGroupId groupId) {
        groupRepository.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Groupe pédagogique introuvable"));
        return membershipRepository.findActiveByGroupId(groupId);
    }
}
