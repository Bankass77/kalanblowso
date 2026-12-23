package ml.kalanblowso.assessment.application.service;

import ml.kalanblowso.assessment.application.command.EnterGradeCmd;
import ml.kalanblowso.assessment.application.port.in.EnterGradeUseCase;
import ml.kalanblowso.assessment.application.port.output.GradeRepository;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.model.GradeStatus;
import ml.kalanblowso.assessment.domain.model.GradingScale;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;

import java.util.UUID;

public class EnterGradeService implements EnterGradeUseCase {

    private final GradeRepository gradeRepository;

    public EnterGradeService(GradeRepository gradeRepository) {
        this.gradeRepository = gradeRepository;
    }

    @Override
    public GradeId enter(EnterGradeCmd cmd) {
        Grade grade = new Grade(
                new GradeId(UUID.randomUUID()),
                new EvaluationId(cmd.evaluationId()),
                cmd.learnerId(),
                cmd.value(),
                cmd.status(),
                new GradingScale(UUID.randomUUID(), 0, 20)
        );
        gradeRepository.save(grade);
        return grade.id();
    }
}
