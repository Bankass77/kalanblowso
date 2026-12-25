package ml.kalanblowso.assessment.application.port.output;

import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;

import java.util.Optional;

public interface ReportCardRepository {
    Optional<ReportCard> findById(ReportCardId id);
    void save(ReportCard reportCard);
}
