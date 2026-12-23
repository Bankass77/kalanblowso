package ml.kalanblowso.attendance.application.command;

import java.util.UUID;

public record RecordPresenceCmd(
        UUID enrollmentId,
        UUID sessionId,
        String status
) {
}
