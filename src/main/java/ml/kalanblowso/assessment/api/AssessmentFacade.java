package ml.kalanblowso.assessment.api;

import ml.kalanblowso.assessment.domain.vo.GradeId;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;

import java.util.Optional;

public interface AssessmentFacade {
    Optional<ReportCardView> findReportCard(ReportCardId id);
}
