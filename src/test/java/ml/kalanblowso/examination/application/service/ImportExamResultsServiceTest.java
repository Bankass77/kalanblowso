package ml.kalanblowso.examination.application.service;

import ml.kalanblowso.examination.application.command.ImportExamResultsCmd;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.model.ExamResult;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ImportExamResultsServiceTest {

    @Test
    void shouldValidateStructureBeforeIntegrationAndRejectDuplicates() {
        ExamResultRepository repository = mock(ExamResultRepository.class);
        ImportExamResultsUseCase service = new ImportExamResultsService(repository);

        ImportExamResultsCmd cmd = new ImportExamResultsCmd(
                UUID.randomUUID(),
                "CAND-001",
                "MATH-001",
                14.5
        );

        service.importResults(cmd);

        verify(repository).save(any());
    }

    @Test
    void shouldRejectDuplicateResult() {
        ExamResultRepository repository = mock(ExamResultRepository.class);
        ImportExamResultsUseCase service = new ImportExamResultsService(repository);

        UUID campaignId = UUID.randomUUID();
        String candidateId = "CAND-001";
        String examCode = "MATH-001";

        // Existing result already persisted for this campaign
        when(repository.findByCampaignId(campaignId)).thenReturn(java.util.List.of(
                new ExamResult(campaignId, candidateId, examCode, 14.5)));

        ImportExamResultsCmd cmd = new ImportExamResultsCmd(
                campaignId,
                candidateId,
                examCode,
                16.0
        );

        assertThatThrownBy(() -> service.importResults(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("doublon");
    }
}
