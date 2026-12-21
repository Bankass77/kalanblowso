package ml.kalanblowso.studentregistry.application.usecases;

import ml.kalanblowso.studentregistry.application.command.LinkGuardianCmd;
import ml.kalanblowso.studentregistry.application.port.input.StudentRegistryInputPort;
import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkGuardianServiceTest {

    @Mock
    private LearnerRepository learnerRepository;

    @Mock
    private GuardianRepository guardianRepository;

    @InjectMocks
    private StudentRegistryInputPort service;

    @Test
    void devraitRejeterLearnerInexistant() {
        when(learnerRepository.findById(any(LearnerId.class))).thenReturn(Optional.empty());

        LinkGuardianCmd cmd = new LinkGuardianCmd(
                new LearnerId(UUID.randomUUID()), UUID.randomUUID(),
                "pere", "0123456789", "pere@exemple.ml", true,
                UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> service.associerResponsable(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Learner introuvable");

        verify(guardianRepository, never()).save(any());
    }
}
