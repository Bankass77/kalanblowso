package ml.kalanblowso.assessment.application.service;

import ml.kalanblowso.assessment.api.AssessmentFacade;
import ml.kalanblowso.assessment.api.GradeView;
import ml.kalanblowso.assessment.api.ReportCardView;
import ml.kalanblowso.assessment.application.port.output.ReportCardRepository;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssessmentFacadeImpl implements AssessmentFacade {

    private final ReportCardRepository reportCardRepository;

    public AssessmentFacadeImpl(ReportCardRepository reportCardRepository) {
        this.reportCardRepository = reportCardRepository;
    }

    @Override
    public Optional<ReportCardView> findReportCard(ReportCardId id) {
        return reportCardRepository.findById(id)
                .map(reportCard -> {
                    List<GradeView> grades = reportCard.details().stream()
                            .map(detail -> new GradeView(
                                    detail.gradeId(),
                                    detail.value(),
                                    detail.status() == null ? null : detail.status().name()))
                            .toList();
                    return new ReportCardView(
                            reportCard.id().toString(),
                            reportCard.learnerId().toString(),
                            reportCard.periodId(),
                            grades,
                            reportCard.average());
                });
    }
}
