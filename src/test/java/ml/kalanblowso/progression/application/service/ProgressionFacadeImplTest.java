package ml.kalanblowso.progression.application.service;

import ml.kalanblowso.progression.api.ProgressionDecisionView;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;
import ml.kalanblowso.progression.application.port.output.ProgressionDecisionRepository;
import ml.kalanblowso.progression.domain.model.ClassCouncil;
import ml.kalanblowso.progression.domain.model.ProgressionDecision;
import ml.kalanblowso.progression.domain.model.ProgressionDecisionStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProgressionFacadeImplTest {

    @Test
    void shouldFindDecisionsByCampaignViaCouncils() {
        ClassCouncilRepository councilRepository = mock(ClassCouncilRepository.class);
        ProgressionDecisionRepository decisionRepository = mock(ProgressionDecisionRepository.class);
        ProgressionFacadeImpl facade = new ProgressionFacadeImpl(councilRepository, decisionRepository);
        UUID campaignId = UUID.randomUUID();
        UUID councilId = UUID.randomUUID();
        UUID decisionId = UUID.randomUUID();
        when(councilRepository.findByCampaignId(campaignId)).thenReturn(List.of(
                new ClassCouncil(councilId, "CLASSE-1", "TRIMESTRE-1", campaignId)));
        when(decisionRepository.findByClassCouncilId(councilId)).thenReturn(List.of(
                new ProgressionDecision(decisionId, councilId, "learner-1", ProgressionDecisionStatus.PENDING)));

        Optional<List<ProgressionDecisionView>> views = facade.findDecisions(campaignId);

        assertThat(views).isPresent();
        assertThat(views.get()).hasSize(1);
        assertThat(views.get().get(0).id()).isEqualTo(decisionId.toString());
        assertThat(views.get().get(0).learnerId()).isEqualTo("learner-1");
        assertThat(views.get().get(0).status()).isEqualTo("PENDING");
    }
}
