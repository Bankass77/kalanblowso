package ml.kalanblowso.assessment.domain.dto;

import java.util.List;

public record ReportCardDto(
        String id,
        String learnerId,
        String periodId,
        List<GradeDto> grades,
        Double average
) {
}
