package ml.kalanblowso.progression.domain.dto;

import java.util.UUID;

public record ProgressionDecisionDto(
        UUID id,
        String learnerId,
        String status
) {
}
