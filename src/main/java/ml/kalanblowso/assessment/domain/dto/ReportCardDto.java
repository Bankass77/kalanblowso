package ml.kalanblowso.assessment.domain.dto;

import java.util.List;

public record ReportCardDto(
        String id,
        String learnerId,
        String periodId,
        List<GradeDto> grades,
        Double average
) {
    public ReportCardDto {
        grades = grades == null ? List.of() : List.copyOf(grades);
    }
}
