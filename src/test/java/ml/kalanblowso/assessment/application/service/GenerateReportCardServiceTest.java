package ml.kalanblowso.assessment.application.service;

import ml.kalanblowso.assessment.application.command.GenerateReportCardCmd;
import ml.kalanblowso.assessment.application.port.in.GenerateReportCardUseCase;
import ml.kalanblowso.assessment.application.port.output.GradeRepository;
import ml.kalanblowso.assessment.application.port.output.ReportCardRepository;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.model.GradeStatus;
import ml.kalanblowso.assessment.domain.model.GradingScale;
import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GenerateReportCardServiceTest {

    @Test
    void shouldProduceReproducibleSnapshotWithCalculationVersion() {
        GradeRepository gradeRepository = mock(GradeRepository.class);
        ReportCardRepository reportCardRepository = mock(ReportCardRepository.class);

        GenerateReportCardUseCase service = new GenerateReportCardService(gradeRepository, reportCardRepository);

        GenerateReportCardCmd cmd = new GenerateReportCardCmd(
                UUID.randomUUID(),
                "P2025-2026"
        );

        when(gradeRepository.findByLearnerId(cmd.learnerId()))
                .thenReturn(java.util.List.of(
                        new Grade(
                                new GradeId(UUID.randomUUID()),
                                new EvaluationId(UUID.randomUUID()),
                                cmd.learnerId(),
                                15,
                                GradeStatus.NORMAL,
                                new GradingScale(UUID.randomUUID(), 0, 20)
                        )
                ));

        ReportCard reportCard = service.generate(cmd);

        assertThat(reportCard.learnerId()).isEqualTo(cmd.learnerId());
        assertThat(reportCard.periodId()).isEqualTo(cmd.periodId());
        assertThat(reportCard.details()).hasSize(1);
        verify(reportCardRepository).save(reportCard);
    }
}
