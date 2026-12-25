package ml.kalanblowso.examination.application.service;

import ml.kalanblowso.examination.api.ExamResultView;
import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.model.ExamResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExaminationFacadeImplTest {

    @Test
    void shouldFindResultsByCampaign() {
        ExamResultRepository repository = mock(ExamResultRepository.class);
        ExaminationFacadeImpl facade = new ExaminationFacadeImpl(repository);
        UUID campaignId = UUID.randomUUID();
        when(repository.findByCampaignId(campaignId)).thenReturn(List.of(
                new ExamResult(campaignId, "cand-1", "MATH-001", 14.5)));

        Optional<List<ExamResultView>> views = facade.findResults(
                new ml.kalanblowso.examination.domain.vo.ExamCampaignId(campaignId));

        assertThat(views).isPresent();
        assertThat(views.get()).hasSize(1);
        assertThat(views.get().get(0).campaignId()).isEqualTo(campaignId.toString());
        assertThat(views.get().get(0).candidateId()).isEqualTo("cand-1");
        assertThat(views.get().get(0).examCode()).isEqualTo("MATH-001");
        assertThat(views.get().get(0).score()).isEqualTo(14.5);
    }
}
