package ml.kalanblowso.teaching.application.command;

import java.util.UUID;

public record CreateTimetableCmd(
        UUID id,
        String classId,
        String period,
        String roomId
) {
}
