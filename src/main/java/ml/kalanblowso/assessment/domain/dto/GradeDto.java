package ml.kalanblowso.assessment.domain.dto;

import ml.kalanblowso.assessment.domain.vo.GradeId;

public record GradeDto(
        GradeId id,
        Integer value,
        String status
) {
}
