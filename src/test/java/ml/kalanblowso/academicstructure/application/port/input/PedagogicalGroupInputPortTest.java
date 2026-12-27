package ml.kalanblowso.academicstructure.application.port.input;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupMembershipRepository;
import ml.kalanblowso.academicstructure.application.port.output.PedagogicalGroupRepository;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;

class PedagogicalGroupInputPortTest {

    @Test
    void assignLearner_refuseQuandEleveDejaDansUnGroupeActif() {
        PedagogicalGroupRepository groupRepo = mock(PedagogicalGroupRepository.class);
        PedagogicalGroupMembershipRepository membershipRepo = mock(PedagogicalGroupMembershipRepository.class);
        PedagogicalGroupInputPort port = new PedagogicalGroupInputPort(groupRepo, membershipRepo);

        UUID classId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        PedagogicalGroupId groupId = new PedagogicalGroupId(UUID.randomUUID());
        when(groupRepo.findById(groupId)).thenReturn(Optional.of(new PedagogicalGroup(groupId, new SchoolClassId(classId), "G1", "Groupe 1", true)));
        when(membershipRepo.findActiveByLearnerAndClass(learnerId, classId))
                .thenReturn(Optional.of(new PedagogicalGroupMembership(UUID.randomUUID(), groupId, learnerId, java.time.LocalDate.now(), null, true)));

        assertThatThrownBy(() -> port.assignLearner(groupId, learnerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("déjà à un groupe");

        verify(membershipRepo, never()).save(any());
    }
}
