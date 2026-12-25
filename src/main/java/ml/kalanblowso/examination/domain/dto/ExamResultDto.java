package ml.kalanblowso.examination.domain.dto;

import java.util.UUID;

public record ExamResultDto(
        UUID campaignId,
        String candidateId,
        String examCode,
        Double score
) {
}
