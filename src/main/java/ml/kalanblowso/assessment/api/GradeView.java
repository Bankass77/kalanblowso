package ml.kalanblowso.assessment.api;

import ml.kalanblowso.assessment.domain.vo.GradeId;

public record GradeView(
        GradeId id,
        Integer value,
        String status
) {
}
