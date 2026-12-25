package ml.kalanblowso.assessment.infrastructure.adapter.out;

import ml.kalanblowso.assessment.application.port.output.ReportCardRepository;
import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.ReportCardJpaEntity;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository.ReportCardJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReportCardRepositoryAdapter implements ReportCardRepository {

    private final ReportCardJpaRepository reportCardJpaRepository;

    public ReportCardRepositoryAdapter(ReportCardJpaRepository reportCardJpaRepository) {
        this.reportCardJpaRepository = reportCardJpaRepository;
    }

    @Override
    public Optional<ReportCard> findById(ReportCardId id) {
        return reportCardJpaRepository.findById(id.getId()).map(ReportCardJpaEntity::toDomaine);
    }

    @Override
    public void save(ReportCard reportCard) {
        reportCardJpaRepository.save(ReportCardJpaEntity.fromDomaine(reportCard));
    }
}
