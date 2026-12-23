package ml.kalanblowso.attendance.application.command;

import java.util.UUID;

public record JustifyAbsenceCmd(
        UUID attendanceRecordId,
        UUID deciderId,
        String document,
        boolean approved
) {
}
