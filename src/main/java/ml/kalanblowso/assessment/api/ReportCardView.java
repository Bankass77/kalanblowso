package ml.kalanblowso.assessment.api;

import java.util.List;

public record ReportCardView(
        String id,
        String learnerId,
        String periodId,
        List<GradeView> grades,
        Double average
) {
}
