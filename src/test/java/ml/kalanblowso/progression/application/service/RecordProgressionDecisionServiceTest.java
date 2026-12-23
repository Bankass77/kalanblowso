package ml.kalanblowso.progression.application.service;

import ml.kalanblowso.progression.application.command.RecordProgressionDecisionCmd;
import ml.kalanblowso.progression.application.port.in.RecordProgressionDecisionUseCase;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;
import ml.kalanblowso.progression.application.port.output.ProgressionDecisionRepository;
import ml.kalanblowso.progression.domain.model.ProgressionDecision;
import ml.kalanblowso.progression.domain.model.ProgressionDecisionStatus;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class RecordProgressionDecisionServiceTest {

    @Test
    void shouldRequireCompleteDataBeforeLocking() {
        ClassCouncilRepository councilRepository = mock(ClassCouncilRepository.class);
        ProgressionDecisionRepository decisionRepository = mock(ProgressionDecisionRepository.class);

        RecordProgressionDecisionUseCase service = new RecordProgressionDecisionService(councilRepository, decisionRepository);

        UUID councilId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();

        RecordProgressionDecisionCmd cmd = new RecordProgressionDecisionCmd(
                councilId,
                "",  // blank learnerId = données incomplètes
                ProgressionDecisionStatus.PENDING
        );

        when(councilRepository.existsById(councilId)).thenReturn(true);
        when(decisionRepository.existsById(any())).thenReturn(false);

        // Should require complete data - missing learner results/attendance
        assertThatThrownBy(() -> service.record(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("données incomplètes");
    }
}
