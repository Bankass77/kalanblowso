package ml.kalanblowso.assessment.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.assessment.application.command.GenerateReportCardCmd;
import ml.kalanblowso.assessment.application.port.in.GenerateReportCardUseCase;
import ml.kalanblowso.assessment.application.port.output.GradeRepository;
import ml.kalanblowso.assessment.application.port.output.ReportCardRepository;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.model.ReportCardDetail;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GenerateReportCardService implements GenerateReportCardUseCase {

    private final GradeRepository gradeRepository;
    private final ReportCardRepository reportCardRepository;

    public GenerateReportCardService(GradeRepository gradeRepository, ReportCardRepository reportCardRepository) {
        this.gradeRepository = gradeRepository;
        this.reportCardRepository = reportCardRepository;
    }

    @Override
    public ReportCard generate(GenerateReportCardCmd cmd) {
        List<Grade> grades = gradeRepository.findByLearnerId(cmd.learnerId());

        List<ReportCardDetail> details = grades.stream()
                .map(grade -> new ReportCardDetail(
                        UUID.randomUUID(),
                        grade.id(),
                        grade.evaluationId(),
                        "Matiere",
                        grade.value(),
                        grade.status()
                ))
                .collect(Collectors.toList());

        java.util.OptionalDouble avg = details.stream()
                .filter(d -> d.value() != null)
                .mapToInt(d -> d.value())
                .average();
        Double average = avg.isPresent() ? avg.getAsDouble() : null;

        ReportCard reportCard = new ReportCard(
                UUID.randomUUID(),
                cmd.learnerId(),
                cmd.periodId(),
                details,
                average
        );
        reportCardRepository.save(reportCard);
        return reportCard;
    }
}
