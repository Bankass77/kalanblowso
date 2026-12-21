package ml.kalanblowso.educationreference.application.usecases;

import ml.kalanblowso.educationreference.application.command.PublishReferenceVersionCmd;
import ml.kalanblowso.educationreference.application.port.input.VersionReferenceInputPort;
import ml.kalanblowso.educationreference.application.port.output.ReferenceVersionRepository;
import ml.kalanblowso.educationreference.domain.model.ReferenceVersion;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VersionReferenceServiceTest {

    @Mock
    private ReferenceVersionRepository repository;

    @InjectMocks
    private VersionReferenceInputPort service;

    @Test
    void devraitRejeterModificationVersionPubliee() {
        ReferenceId id = new ReferenceId(UUID.randomUUID());
        ReferenceVersion publiee = new ReferenceVersion(
                id, "1.0", true, Instant.now()
        );
        when(repository.findById(id)).thenReturn(Optional.of(publiee));

        PublishReferenceVersionCmd cmd = new PublishReferenceVersionCmd(
                id, "1.1", UUID.randomUUID(), "maj", "UPDATE"
        );

        assertThatThrownBy(() -> service.publierVersion(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("immuable");

        verify(repository, never()).save(any());
    }
}
