package ml.kalanblowso.assessment.application.port.in;

import ml.kalanblowso.assessment.application.command.EnterGradeCmd;
import ml.kalanblowso.assessment.domain.vo.GradeId;

public interface EnterGradeUseCase {
    GradeId enter(EnterGradeCmd cmd);
}
