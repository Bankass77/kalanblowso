package ml.kalanblowso.assessment.application.service;

import ml.kalanblowso.assessment.api.ReportCardView;
import ml.kalanblowso.assessment.application.port.output.ReportCardRepository;
import ml.kalanblowso.assessment.domain.model.GradeStatus;
import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.model.ReportCardDetail;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AssessmentFacadeImplTest {

    @Test
    void shouldFindReportCardWithGrades() {
        ReportCardRepository repository = mock(ReportCardRepository.class);
        AssessmentFacadeImpl facade = new AssessmentFacadeImpl(repository);
        UUID cardId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        UUID gradeId = UUID.randomUUID();
        ReportCardId id = new ReportCardId(cardId);
        when(repository.findById(id)).thenReturn(Optional.of(new ReportCard(
                cardId,
                learnerId,
                "TRIMESTRE-1",
                List.of(new ReportCardDetail(
                        UUID.randomUUID(),
                        new GradeId(gradeId),
                        new EvaluationId(UUID.randomUUID()),
                        "Mathematiques",
                        15,
                        GradeStatus.NORMAL)),
                15.0)));

        Optional<ReportCardView> view = facade.findReportCard(id);

        assertThat(view).isPresent();
        assertThat(view.get().id()).isEqualTo(cardId.toString());
        assertThat(view.get().learnerId()).isEqualTo(learnerId.toString());
        assertThat(view.get().periodId()).isEqualTo("TRIMESTRE-1");
        assertThat(view.get().average()).isEqualTo(15.0);
        assertThat(view.get().grades()).hasSize(1);
        assertThat(view.get().grades().get(0).id()).isEqualTo(new GradeId(gradeId));
        assertThat(view.get().grades().get(0).value()).isEqualTo(15);
        assertThat(view.get().grades().get(0).status()).isEqualTo("NORMAL");
    }

    @Test
    void shouldReturnEmptyForUnknownReportCard() {
        ReportCardRepository repository = mock(ReportCardRepository.class);
        AssessmentFacadeImpl facade = new AssessmentFacadeImpl(repository);
        ReportCardId id = new ReportCardId(UUID.randomUUID());
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThat(facade.findReportCard(id)).isEmpty();
    }
}
